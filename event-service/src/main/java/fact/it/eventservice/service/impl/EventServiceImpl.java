package fact.it.eventservice.service.impl;

import fact.it.eventservice.client.UserClient;
import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.ShiftRequest;
import fact.it.eventservice.dto.UserResponse;
import fact.it.eventservice.mapper.EventMapper;
import fact.it.eventservice.model.Event;
import fact.it.eventservice.repository.EventRepository;
import fact.it.eventservice.service.EventService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private static final String ORGANIZER_ROLE = "ORGANIZER";

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final UserClient userClient;

    @Override
    public List<EventResponse> getEvents() {
        return eventRepository.findAll().stream().map(eventMapper::toResponse).toList();
    }

    @Override
    public EventResponse getEvent(String id) {
        return eventRepository
                .findById(id)
                .map(eventMapper::toResponse)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @Override
    public EventResponse createEvent(String userEmail, EventRequest request) {
        checkOrganizer(userEmail);
        checkDatesAndTimes(request);
        Event event = eventMapper.toEntity(request);
        event.getShifts().forEach(shift -> shift.setId(UUID.randomUUID().toString()));
        return eventMapper.toResponse(eventRepository.save(event));
    }

    private void checkOrganizer(String userEmail) {
        UserResponse user = userClient.getCurrentUser(userEmail);
        // Zonder profiel is user null.
        if (user == null || !ORGANIZER_ROLE.equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only organizers can create events");
        }
    }

    private void checkDatesAndTimes(EventRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "End date cannot be before start date");
        }
        for (ShiftRequest shift : request.getShifts()) {
            if (!shift.getEndTime().isAfter(shift.getStartTime())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Shift end time must be after start time");
            }
        }
    }
}
