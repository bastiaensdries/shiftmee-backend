package fact.it.registrationservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.StatusRequest;
import fact.it.registrationservice.dto.VolunteerResponse;
import fact.it.registrationservice.model.RegistrationStatus;
import fact.it.registrationservice.service.RegistrationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

    private static final String HEADER = "X-User-Email";
    private static final String EMAIL = "vrijwilliger@example.com";
    private static final String VALID_BODY =
            """
            { "eventId": "event-id", "shiftId": "shift-id", "motivation": "Ik help graag" }
            """;
    private static final String STATUS_BODY = "{ \"status\": \"APPROVED\" }";
    private static final String REGISTRATION_JSON =
            """
            {
              "id": 1,
              "eventId": "event-id",
              "eventName": "Zomerfestival",
              "shiftId": "shift-id",
              "shiftName": "Bar",
              "startTime": "2027-07-10T18:00:00",
              "endTime": "2027-07-10T22:00:00",
              "volunteer": {
                "email": "vrijwilliger@example.com",
                "name": "Test Vrijwilliger",
                "phone": "0470 00 00 00",
                "imageUrl": null
              },
              "motivation": "Ik help graag",
              "status": "PENDING",
              "createdAt": "2027-05-02T14:30:00"
            }
            """;

    private final MockMvc mockMvc;

    @MockitoBean private RegistrationService registrationService;

    RegistrationControllerTest(@Autowired MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void getRegistrations_loggedIn_returnsOkWithRegistrations() throws Exception {
        // Arrange
        when(registrationService.getRegistrations(EMAIL)).thenReturn(List.of(registration()));

        // Act and assert
        mockMvc.perform(get("/api/registrations").header(HEADER, EMAIL))
                .andExpect(status().isOk())
                .andExpect(exactJson("[" + REGISTRATION_JSON + "]"));
    }

    @Test
    void getRegistrations_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(get("/api/registrations"))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(registrationService);
    }

    @Test
    void createRegistration_validRequest_returnsCreatedWithRegistration() throws Exception {
        // Arrange
        RegistrationRequest request =
                new RegistrationRequest("event-id", "shift-id", "Ik help graag");
        when(registrationService.createRegistration(EMAIL, request)).thenReturn(registration());

        // Act and assert
        mockMvc.perform(
                        post("/api/registrations")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(exactJson(REGISTRATION_JSON));
    }

    @Test
    void createRegistration_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/registrations")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(registrationService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void createRegistration_invalidBody_returnsBadRequest(String message, String body)
            throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/registrations")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage(message));
        verifyNoInteractions(registrationService);
    }

    @Test
    void createRegistration_alreadyRegistered_returnsConflict() throws Exception {
        // Arrange
        when(registrationService.createRegistration(any(), any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.CONFLICT, "Already registered for this shift"));

        // Act and assert
        mockMvc.perform(
                        post("/api/registrations")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(errorMessage("Already registered for this shift"));
    }

    @Test
    void updateStatus_validRequest_returnsOkWithRegistration() throws Exception {
        // Arrange
        StatusRequest request = new StatusRequest(RegistrationStatus.APPROVED);
        when(registrationService.updateStatus(EMAIL, 1L, request)).thenReturn(registration());

        // Act and assert
        mockMvc.perform(
                        put("/api/registrations/1")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(STATUS_BODY))
                .andExpect(status().isOk())
                .andExpect(exactJson(REGISTRATION_JSON));
    }

    @Test
    void updateStatus_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(
                        put("/api/registrations/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(STATUS_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(registrationService);
    }

    @Test
    void updateStatus_statusMissing_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        put("/api/registrations/1")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Status is required"));
        verifyNoInteractions(registrationService);
    }

    @Test
    void updateStatus_unknownStatus_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        put("/api/registrations/1")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"status\": \"MISSCHIEN\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Invalid request body"));
        verifyNoInteractions(registrationService);
    }

    // De regels uit de tabel in de taak, en een body die geen JSON is.
    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("Event id is required", body(" ", "shift-id", "")),
                Arguments.of("Shift id is required", body("event-id", " ", "")),
                Arguments.of(
                        "Motivation can be at most 500 characters",
                        body("event-id", "shift-id", "a".repeat(501))),
                Arguments.of("Invalid request body", "{ eventId"));
    }

    private static String body(String eventId, String shiftId, String motivation) {
        return "{ \"eventId\": \"%s\", \"shiftId\": \"%s\", \"motivation\": \"%s\" }"
                .formatted(eventId, shiftId, motivation);
    }

    // STRICT: er mogen ook geen extra velden in het antwoord staan.
    private static ResultMatcher exactJson(String json) {
        return content().json(json, JsonCompareMode.STRICT);
    }

    private static ResultMatcher errorMessage(String message) {
        return exactJson("{ \"message\": \"" + message + "\" }");
    }

    private static RegistrationResponse registration() {
        return RegistrationResponse.builder()
                .id(1L)
                .eventId("event-id")
                .eventName("Zomerfestival")
                .shiftId("shift-id")
                .shiftName("Bar")
                .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                .volunteer(
                        VolunteerResponse.builder()
                                .email(EMAIL)
                                .name("Test Vrijwilliger")
                                .phone("0470 00 00 00")
                                .build())
                .motivation("Ik help graag")
                .status(RegistrationStatus.PENDING)
                .createdAt(LocalDateTime.of(2027, 5, 2, 14, 30))
                .build();
    }
}
