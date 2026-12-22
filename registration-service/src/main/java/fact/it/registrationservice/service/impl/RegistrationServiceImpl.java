package fact.it.registrationservice.service.impl;

import fact.it.registrationservice.client.EventClient;
import fact.it.registrationservice.client.UserClient;
import fact.it.registrationservice.dto.EventResponse;
import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.ShiftResponse;
import fact.it.registrationservice.dto.StatusRequest;
import fact.it.registrationservice.dto.UserResponse;
import fact.it.registrationservice.mapper.RegistrationMapper;
import fact.it.registrationservice.model.Registration;
import fact.it.registrationservice.model.RegistrationStatus;
import fact.it.registrationservice.repository.RegistrationRepository;
import fact.it.registrationservice.service.RegistrationService;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private static final String ORGANIZER_ROLE = "ORGANIZER";

    private final RegistrationRepository registrationRepository;
    private final RegistrationMapper registrationMapper;
    private final EventClient eventClient;
    private final UserClient userClient;

    @Override
    public List<RegistrationResponse> getRegistrations(String userEmail) {
        UserResponse user = findUser(userEmail);
        List<Registration> registrations =
                isOrganizer(user)
                        ? registrationRepository.findAll()
                        : registrationRepository.findByVolunteerEmail(user.getEmail());
        if (registrations.isEmpty()) {
            return List.of();
        }
        Map<String, UserResponse> volunteers = findVolunteers(registrations);
        return registrations.stream()
                .map(
                        registration ->
                                registrationMapper.toResponse(
                                        registration,
                                        volunteers.get(registration.getVolunteerEmail())))
                .toList();
    }

    @Override
    public RegistrationResponse createRegistration(String userEmail, RegistrationRequest request) {
        UserResponse user = findUser(userEmail);
        EventResponse event = findEvent(request.getEventId());
        ShiftResponse shift = findShift(event, request.getShiftId());
        // Het adres uit het profiel, zodat we het profiel later op exact dat adres terugvinden.
        String volunteerEmail = user.getEmail();
        if (registrationRepository.existsByShiftIdAndVolunteerEmail(
                shift.getId(), volunteerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Already registered for this shift");
        }
        Registration registration =
                registrationMapper.toEntity(volunteerEmail, request, event, shift);
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setCreatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return registrationMapper.toResponse(registrationRepository.save(registration), user);
    }

    @Override
    public RegistrationResponse updateStatus(String userEmail, Long id, StatusRequest request) {
        checkOrganizer(userEmail);
        RegistrationStatus status = request.getStatus();
        if (status == RegistrationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status must be APPROVED or REJECTED");
        }
        Registration registration =
                registrationRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Registration not found"));
        // Wie al goedgekeurd is, heeft al een plaats en telt niet opnieuw mee.
        if (status == RegistrationStatus.APPROVED
                && registration.getStatus() != RegistrationStatus.APPROVED) {
            checkFreePlace(registration);
        }
        // Voor het bewaren: antwoordt de user-service niet, dan wijzigt er niets.
        UserResponse volunteer =
                findVolunteers(List.of(registration)).get(registration.getVolunteerEmail());
        registration.setStatus(status);
        return registrationMapper.toResponse(registrationRepository.save(registration), volunteer);
    }

    private UserResponse findUser(String userEmail) {
        UserResponse user = userClient.getCurrentUser(userEmail);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return user;
    }

    private void checkOrganizer(String userEmail) {
        UserResponse user = userClient.getCurrentUser(userEmail);
        // Zonder profiel is user null.
        if (user == null || !isOrganizer(user)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only organizers can decide on registrations");
        }
    }

    private boolean isOrganizer(UserResponse user) {
        return ORGANIZER_ROLE.equals(user.getRole());
    }

    private EventResponse findEvent(String eventId) {
        EventResponse event = eventClient.getEvent(eventId);
        if (event == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }
        return event;
    }

    private ShiftResponse findShift(EventResponse event, String shiftId) {
        return event.getShifts().stream()
                .filter(shift -> shift.getId().equals(shiftId))
                .findFirst()
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found"));
    }

    private void checkFreePlace(Registration registration) {
        ShiftResponse shift =
                findShift(findEvent(registration.getEventId()), registration.getShiftId());
        long approved =
                registrationRepository.countByShiftIdAndStatus(
                        shift.getId(), RegistrationStatus.APPROVED);
        if (approved >= shift.getHelpersNeeded()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Shift is full");
        }
    }

    // Per e-mailadres, want de user-service geeft de profielen niet in een vaste volgorde.
    private Map<String, UserResponse> findVolunteers(List<Registration> registrations) {
        List<String> emails =
                registrations.stream().map(Registration::getVolunteerEmail).distinct().toList();
        return userClient.getUsers(emails).stream()
                .collect(Collectors.toMap(UserResponse::getEmail, Function.identity()));
    }
}
