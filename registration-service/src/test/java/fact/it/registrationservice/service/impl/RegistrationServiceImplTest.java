package fact.it.registrationservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {

    private static final String ORGANIZER_EMAIL = "organisator@example.com";
    private static final String AN_EMAIL = "an@example.com";
    private static final String BO_EMAIL = "bo@example.com";
    private static final int HELPERS_NEEDED = 2;

    @Mock private RegistrationRepository registrationRepository;
    @Mock private EventClient eventClient;
    @Mock private UserClient userClient;

    private RegistrationServiceImpl registrationService;

    @BeforeEach
    void setUp() {
        registrationService =
                new RegistrationServiceImpl(
                        registrationRepository, new RegistrationMapper(), eventClient, userClient);
    }

    @Test
    void getRegistrations_volunteer_returnsOnlyOwnRegistrations() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        when(registrationRepository.findByVolunteerEmail(AN_EMAIL))
                .thenReturn(List.of(registration(1L, AN_EMAIL, RegistrationStatus.PENDING)));
        when(userClient.getUsers(List.of(AN_EMAIL))).thenReturn(List.of(volunteer(AN_EMAIL, "An")));

        // Act
        List<RegistrationResponse> registrations = registrationService.getRegistrations(AN_EMAIL);

        // Assert
        assertThat(registrations).extracting(RegistrationResponse::getId).containsExactly(1L);
        assertThat(registrations.get(0).getVolunteer().getName()).isEqualTo("An");
        verify(registrationRepository, never()).findAll();
    }

    @Test
    void getRegistrations_profilesInOtherOrder_linksEachProfileByEmail() {
        // Arrange
        givenOrganizer();
        when(registrationRepository.findAll())
                .thenReturn(
                        List.of(
                                registration(1L, AN_EMAIL, RegistrationStatus.PENDING),
                                registration(2L, BO_EMAIL, RegistrationStatus.APPROVED),
                                registration(3L, AN_EMAIL, RegistrationStatus.REJECTED)));
        when(userClient.getUsers(List.of(AN_EMAIL, BO_EMAIL)))
                .thenReturn(List.of(volunteer(BO_EMAIL, "Bo"), volunteer(AN_EMAIL, "An")));

        // Act
        List<RegistrationResponse> registrations =
                registrationService.getRegistrations(ORGANIZER_EMAIL);

        // Assert
        assertThat(registrations)
                .extracting(RegistrationResponse::getId)
                .containsExactly(1L, 2L, 3L);
        assertThat(registrations)
                .extracting(registration -> registration.getVolunteer().getName())
                .containsExactly("An", "Bo", "An");
    }

    @Test
    void getRegistrations_noRegistrations_returnsEmptyListWithoutAskingProfiles() {
        // Arrange
        givenOrganizer();
        when(registrationRepository.findAll()).thenReturn(List.of());

        // Act
        List<RegistrationResponse> registrations =
                registrationService.getRegistrations(ORGANIZER_EMAIL);

        // Assert
        assertThat(registrations).isEmpty();
        verify(userClient, never()).getUsers(any());
    }

    @Test
    void getRegistrations_userHasNoProfile_throwsNotFound() {
        // Arrange
        when(userClient.getCurrentUser(AN_EMAIL)).thenReturn(null);

        // Act and assert
        assertFails(
                () -> registrationService.getRegistrations(AN_EMAIL),
                HttpStatus.NOT_FOUND,
                "User not found");
    }

    @Test
    void createRegistration_validRequest_savesPendingRegistration() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        givenEvent();
        when(registrationRepository.existsByShiftIdAndVolunteerEmail("bar", AN_EMAIL))
                .thenReturn(false);
        givenSaveSucceeds();

        // Act
        RegistrationResponse response =
                registrationService.createRegistration(AN_EMAIL, request("bar"));

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.PENDING);
        assertThat(response.getCreatedAt())
                .isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS))
                .hasNano(0);
        assertThat(response.getEventName()).isEqualTo("Zomerfestival");
        assertThat(response.getShiftName()).isEqualTo("Bar");
        assertThat(response.getMotivation()).isEqualTo("Ik help graag");
        assertThat(response.getVolunteer().getEmail()).isEqualTo(AN_EMAIL);
        assertThat(response.getVolunteer().getName()).isEqualTo("An");
        verify(registrationRepository).save(any());
    }

    @Test
    void createRegistration_userHasNoProfile_throwsNotFound() {
        // Arrange
        when(userClient.getCurrentUser(AN_EMAIL)).thenReturn(null);

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("bar")),
                HttpStatus.NOT_FOUND,
                "User not found");
    }

    @Test
    void createRegistration_eventDoesNotExist_throwsNotFound() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        when(eventClient.getEvent("event-id")).thenReturn(null);

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("bar")),
                HttpStatus.NOT_FOUND,
                "Event not found");
    }

    @Test
    void createRegistration_shiftNotInEvent_throwsNotFound() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        givenEvent();

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("onbekend")),
                HttpStatus.NOT_FOUND,
                "Shift not found");
    }

    @Test
    void createRegistration_alreadyRegistered_throwsConflict() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        givenEvent();
        when(registrationRepository.existsByShiftIdAndVolunteerEmail("bar", AN_EMAIL))
                .thenReturn(true);

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("bar")),
                HttpStatus.CONFLICT,
                "Already registered for this shift");
    }

    @Test
    void createRegistration_userServiceUnavailable_passesErrorOn() {
        // Arrange
        when(userClient.getCurrentUser(AN_EMAIL))
                .thenThrow(unavailable("User service is unavailable"));

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("bar")),
                HttpStatus.SERVICE_UNAVAILABLE,
                "User service is unavailable");
    }

    @Test
    void createRegistration_eventServiceUnavailable_passesErrorOn() {
        // Arrange
        givenVolunteer(AN_EMAIL, "An");
        when(eventClient.getEvent("event-id"))
                .thenThrow(unavailable("Event service is unavailable"));

        // Act and assert
        assertFails(
                () -> registrationService.createRegistration(AN_EMAIL, request("bar")),
                HttpStatus.SERVICE_UNAVAILABLE,
                "Event service is unavailable");
    }

    @Test
    void updateStatus_lastFreePlace_approvesRegistration() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.PENDING);
        givenEvent();
        givenApproved(HELPERS_NEEDED - 1);
        givenProfileOfAn();
        givenSaveSucceeds();

        // Act
        RegistrationResponse response = updateStatus(RegistrationStatus.APPROVED);

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.APPROVED);
        assertThat(response.getVolunteer().getName()).isEqualTo("An");
        verify(registrationRepository).save(any());
    }

    @Test
    void updateStatus_shiftIsFull_throwsConflict() {
        // Arrange
        givenOrganizer();
        Registration registration = givenRegistration(RegistrationStatus.PENDING);
        givenEvent();
        givenApproved(HELPERS_NEEDED);

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.APPROVED),
                HttpStatus.CONFLICT,
                "Shift is full");
        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.PENDING);
    }

    // De shift is niet nagemaakt: bij weigeren mag de service er niet naar vragen.
    @Test
    void updateStatus_reject_doesNotCheckFreePlaces() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.PENDING);
        givenProfileOfAn();
        givenSaveSucceeds();

        // Act
        RegistrationResponse response = updateStatus(RegistrationStatus.REJECTED);

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.REJECTED);
        verify(eventClient, never()).getEvent(any());
        verify(registrationRepository, never()).countByShiftIdAndStatus(any(), any());
    }

    @Test
    void updateStatus_alreadyApproved_staysApprovedWithoutError() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.APPROVED);
        givenProfileOfAn();
        givenSaveSucceeds();

        // Act
        RegistrationResponse response = updateStatus(RegistrationStatus.APPROVED);

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.APPROVED);
    }

    @Test
    void updateStatus_approvedToRejected_isAllowed() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.APPROVED);
        givenProfileOfAn();
        givenSaveSucceeds();

        // Act
        RegistrationResponse response = updateStatus(RegistrationStatus.REJECTED);

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.REJECTED);
    }

    @Test
    void updateStatus_rejectedToApproved_isAllowed() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.REJECTED);
        givenEvent();
        givenApproved(0);
        givenProfileOfAn();
        givenSaveSucceeds();

        // Act
        RegistrationResponse response = updateStatus(RegistrationStatus.APPROVED);

        // Assert
        assertThat(response.getStatus()).isEqualTo(RegistrationStatus.APPROVED);
    }

    @Test
    void updateStatus_userIsVolunteer_throwsForbidden() {
        // Arrange
        when(userClient.getCurrentUser(ORGANIZER_EMAIL))
                .thenReturn(volunteer(ORGANIZER_EMAIL, "Vrijwilliger"));

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.APPROVED),
                HttpStatus.FORBIDDEN,
                "Only organizers can decide on registrations");
    }

    @Test
    void updateStatus_userHasNoProfile_throwsForbidden() {
        // Arrange
        when(userClient.getCurrentUser(ORGANIZER_EMAIL)).thenReturn(null);

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.APPROVED),
                HttpStatus.FORBIDDEN,
                "Only organizers can decide on registrations");
    }

    @Test
    void updateStatus_statusIsPending_throwsBadRequest() {
        // Arrange
        givenOrganizer();

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.PENDING),
                HttpStatus.BAD_REQUEST,
                "Status must be APPROVED or REJECTED");
    }

    @Test
    void updateStatus_registrationDoesNotExist_throwsNotFound() {
        // Arrange
        givenOrganizer();
        when(registrationRepository.findById(1L)).thenReturn(Optional.empty());

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.APPROVED),
                HttpStatus.NOT_FOUND,
                "Registration not found");
    }

    @Test
    void updateStatus_eventServiceUnavailable_passesErrorOn() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.PENDING);
        when(eventClient.getEvent("event-id"))
                .thenThrow(unavailable("Event service is unavailable"));

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.APPROVED),
                HttpStatus.SERVICE_UNAVAILABLE,
                "Event service is unavailable");
    }

    @Test
    void updateStatus_profileOfVolunteerUnavailable_passesErrorOn() {
        // Arrange
        givenOrganizer();
        givenRegistration(RegistrationStatus.PENDING);
        when(userClient.getUsers(List.of(AN_EMAIL)))
                .thenThrow(unavailable("User service is unavailable"));

        // Act and assert
        assertFails(
                () -> updateStatus(RegistrationStatus.REJECTED),
                HttpStatus.SERVICE_UNAVAILABLE,
                "User service is unavailable");
    }

    private RegistrationResponse updateStatus(RegistrationStatus status) {
        return registrationService.updateStatus(ORGANIZER_EMAIL, 1L, new StatusRequest(status));
    }

    // Bij elke fout wordt er niets bewaard.
    private void assertFails(ThrowingCallable call, HttpStatus status, String reason) {
        assertThatThrownBy(call)
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode()).isEqualTo(status);
                            assertThat(exception.getReason()).isEqualTo(reason);
                        });
        verify(registrationRepository, never()).save(any());
    }

    private void givenOrganizer() {
        when(userClient.getCurrentUser(ORGANIZER_EMAIL))
                .thenReturn(
                        UserResponse.builder().email(ORGANIZER_EMAIL).role("ORGANIZER").build());
    }

    private void givenVolunteer(String email, String name) {
        when(userClient.getCurrentUser(email)).thenReturn(volunteer(email, name));
    }

    private void givenProfileOfAn() {
        when(userClient.getUsers(List.of(AN_EMAIL))).thenReturn(List.of(volunteer(AN_EMAIL, "An")));
    }

    private void givenEvent() {
        ShiftResponse bar =
                ShiftResponse.builder().id("bar").name("Bar").helpersNeeded(HELPERS_NEEDED).build();
        ShiftResponse other =
                ShiftResponse.builder().id("afbraak").name("Afbraak").helpersNeeded(1).build();
        when(eventClient.getEvent("event-id"))
                .thenReturn(new EventResponse("event-id", "Zomerfestival", List.of(other, bar)));
    }

    private Registration givenRegistration(RegistrationStatus status) {
        Registration registration = registration(1L, AN_EMAIL, status);
        when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
        return registration;
    }

    private void givenApproved(long count) {
        when(registrationRepository.countByShiftIdAndStatus("bar", RegistrationStatus.APPROVED))
                .thenReturn(count);
    }

    private void givenSaveSucceeds() {
        when(registrationRepository.save(any())).then(returnsFirstArg());
    }

    private ResponseStatusException unavailable(String reason) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, reason);
    }

    private RegistrationRequest request(String shiftId) {
        return new RegistrationRequest("event-id", shiftId, "Ik help graag");
    }

    private UserResponse volunteer(String email, String name) {
        return UserResponse.builder().email(email).name(name).role("VOLUNTEER").build();
    }

    private Registration registration(Long id, String email, RegistrationStatus status) {
        return Registration.builder()
                .id(id)
                .eventId("event-id")
                .shiftId("bar")
                .volunteerEmail(email)
                .status(status)
                .build();
    }
}
