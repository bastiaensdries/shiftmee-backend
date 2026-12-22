package fact.it.registrationservice.mapper;

import fact.it.registrationservice.dto.EventResponse;
import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.ShiftResponse;
import fact.it.registrationservice.dto.UserResponse;
import fact.it.registrationservice.dto.VolunteerResponse;
import fact.it.registrationservice.model.Registration;
import org.springframework.stereotype.Component;

@Component
public class RegistrationMapper {

    public Registration toEntity(
            String userEmail,
            RegistrationRequest request,
            EventResponse event,
            ShiftResponse shift) {
        return Registration.builder()
                .eventId(event.getId())
                .eventName(event.getName())
                .shiftId(shift.getId())
                .shiftName(shift.getName())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .volunteerEmail(userEmail)
                .motivation(request.getMotivation())
                .build();
    }

    public RegistrationResponse toResponse(Registration registration, UserResponse user) {
        return RegistrationResponse.builder()
                .id(registration.getId())
                .eventId(registration.getEventId())
                .eventName(registration.getEventName())
                .shiftId(registration.getShiftId())
                .shiftName(registration.getShiftName())
                .startTime(registration.getStartTime())
                .endTime(registration.getEndTime())
                .volunteer(toVolunteerResponse(user))
                .motivation(registration.getMotivation())
                .status(registration.getStatus())
                .createdAt(registration.getCreatedAt())
                .build();
    }

    private VolunteerResponse toVolunteerResponse(UserResponse user) {
        return VolunteerResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .imageUrl(user.getImageUrl())
                .build();
    }
}
