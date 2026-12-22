package fact.it.registrationservice.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import fact.it.registrationservice.dto.EventResponse;
import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.ShiftResponse;
import fact.it.registrationservice.dto.UserResponse;
import fact.it.registrationservice.dto.VolunteerResponse;
import fact.it.registrationservice.model.Registration;
import fact.it.registrationservice.model.RegistrationStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class RegistrationMapperTest {

    private static final String EMAIL = "vrijwilliger@example.com";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 7, 10, 18, 0);
    private static final LocalDateTime END_TIME = LocalDateTime.of(2027, 7, 10, 22, 0);
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2027, 5, 2, 14, 30);

    private final RegistrationMapper registrationMapper = new RegistrationMapper();

    @Test
    void toEntity_mapsAllFieldsAndLeavesAutomaticFieldsEmpty() {
        // Arrange
        RegistrationRequest request = request("Ik help graag");

        // Act
        Registration registration =
                registrationMapper.toEntity(EMAIL, request, event(), event().getShifts().get(0));

        // Assert
        assertEquals("event-id", registration.getEventId());
        assertEquals("Zomerfestival", registration.getEventName());
        assertEquals("shift-id", registration.getShiftId());
        assertEquals("Bar", registration.getShiftName());
        assertEquals(START_TIME, registration.getStartTime());
        assertEquals(END_TIME, registration.getEndTime());
        assertEquals(EMAIL, registration.getVolunteerEmail());
        assertEquals("Ik help graag", registration.getMotivation());
        assertNull(registration.getId());
        assertNull(registration.getStatus());
        assertNull(registration.getCreatedAt());
    }

    @Test
    void toEntity_withoutMotivation_leavesMotivationEmpty() {
        // Arrange
        RegistrationRequest request = request(null);

        // Act
        Registration registration =
                registrationMapper.toEntity(EMAIL, request, event(), event().getShifts().get(0));

        // Assert
        assertNull(registration.getMotivation());
    }

    @Test
    void toResponse_mapsAllFields() {
        // Arrange
        Registration registration = registration("Ik help graag");
        UserResponse user =
                UserResponse.builder()
                        .email(EMAIL)
                        .name("Test Vrijwilliger")
                        .phone("0470 00 00 00")
                        .imageUrl("/images/user")
                        .role("VOLUNTEER")
                        .build();

        // Act
        RegistrationResponse response = registrationMapper.toResponse(registration, user);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("event-id", response.getEventId());
        assertEquals("Zomerfestival", response.getEventName());
        assertEquals("shift-id", response.getShiftId());
        assertEquals("Bar", response.getShiftName());
        assertEquals(START_TIME, response.getStartTime());
        assertEquals(END_TIME, response.getEndTime());
        assertEquals("Ik help graag", response.getMotivation());
        assertEquals(RegistrationStatus.APPROVED, response.getStatus());
        assertEquals(CREATED_AT, response.getCreatedAt());

        VolunteerResponse volunteer = response.getVolunteer();
        assertEquals(EMAIL, volunteer.getEmail());
        assertEquals("Test Vrijwilliger", volunteer.getName());
        assertEquals("0470 00 00 00", volunteer.getPhone());
        assertEquals("/images/user", volunteer.getImageUrl());
    }

    @Test
    void toResponse_withNullOptionalFields_mapsNullOptionalFields() {
        // Arrange
        Registration registration = registration(null);
        UserResponse user = UserResponse.builder().email(EMAIL).name("Test Vrijwilliger").build();

        // Act
        RegistrationResponse response = registrationMapper.toResponse(registration, user);

        // Assert
        assertNull(response.getMotivation());
        assertNull(response.getVolunteer().getPhone());
        assertNull(response.getVolunteer().getImageUrl());
    }

    private RegistrationRequest request(String motivation) {
        return RegistrationRequest.builder()
                .eventId("event-id")
                .shiftId("shift-id")
                .motivation(motivation)
                .build();
    }

    private EventResponse event() {
        ShiftResponse shift =
                ShiftResponse.builder()
                        .id("shift-id")
                        .name("Bar")
                        .startTime(START_TIME)
                        .endTime(END_TIME)
                        .helpersNeeded(5)
                        .build();
        return EventResponse.builder()
                .id("event-id")
                .name("Zomerfestival")
                .shifts(List.of(shift))
                .build();
    }

    private Registration registration(String motivation) {
        return Registration.builder()
                .id(1L)
                .eventId("event-id")
                .eventName("Zomerfestival")
                .shiftId("shift-id")
                .shiftName("Bar")
                .startTime(START_TIME)
                .endTime(END_TIME)
                .volunteerEmail(EMAIL)
                .motivation(motivation)
                .status(RegistrationStatus.APPROVED)
                .createdAt(CREATED_AT)
                .build();
    }
}
