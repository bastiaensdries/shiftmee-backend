package fact.it.eventservice.mapper;

import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.LocationDto;
import fact.it.eventservice.dto.ShiftRequest;
import fact.it.eventservice.dto.ShiftResponse;
import fact.it.eventservice.model.Event;
import fact.it.eventservice.model.Location;
import fact.it.eventservice.model.Shift;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public Event toEntity(EventRequest request) {
        return Event.builder()
                .name(request.getName())
                .description(request.getDescription())
                .location(toLocation(request.getLocation()))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .contactEmail(request.getContactEmail())
                .imageUrl(request.getImageUrl())
                .shifts(request.getShifts().stream().map(this::toShift).toList())
                .build();
    }

    public EventResponse toResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .location(toLocationDto(event.getLocation()))
                .startDate(event.getStartDate())
                .endDate(event.getEndDate())
                .contactEmail(event.getContactEmail())
                .imageUrl(event.getImageUrl())
                .shifts(event.getShifts().stream().map(this::toShiftResponse).toList())
                .build();
    }

    private Location toLocation(LocationDto location) {
        return Location.builder()
                .name(location.getName())
                .street(location.getStreet())
                .postalCode(location.getPostalCode())
                .city(location.getCity())
                .build();
    }

    private Shift toShift(ShiftRequest shift) {
        return Shift.builder()
                .name(shift.getName())
                .description(shift.getDescription())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .helpersNeeded(shift.getHelpersNeeded())
                .meetingPoint(shift.getMeetingPoint())
                .imageUrl(shift.getImageUrl())
                .build();
    }

    private LocationDto toLocationDto(Location location) {
        return LocationDto.builder()
                .name(location.getName())
                .street(location.getStreet())
                .postalCode(location.getPostalCode())
                .city(location.getCity())
                .build();
    }

    private ShiftResponse toShiftResponse(Shift shift) {
        return ShiftResponse.builder()
                .id(shift.getId())
                .name(shift.getName())
                .description(shift.getDescription())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .helpersNeeded(shift.getHelpersNeeded())
                .meetingPoint(shift.getMeetingPoint())
                .imageUrl(shift.getImageUrl())
                .build();
    }
}
