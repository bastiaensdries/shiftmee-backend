package fact.it.registrationservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.registrationservice.client.EventClient;
import fact.it.registrationservice.client.UserClient;
import fact.it.registrationservice.dto.EventResponse;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.ShiftResponse;
import fact.it.registrationservice.dto.UserResponse;
import fact.it.registrationservice.model.Registration;
import fact.it.registrationservice.model.RegistrationStatus;
import fact.it.registrationservice.repository.RegistrationRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class RegistrationServiceApplicationIT {

    private static final String HEADER = "X-User-Email";
    private static final String VOLUNTEER_EMAIL = "vrijwilliger@example.com";
    private static final String ORGANIZER_EMAIL = "organisator@example.com";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 7, 11, 22, 0);
    private static final LocalDateTime END_TIME = LocalDateTime.of(2027, 7, 12, 2, 0);
    private static final String BODY =
            """
            { "eventId": "event-id", "shiftId": "shift-id", "motivation": "Ik help graag" }
            """;

    @Container @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    // De andere services draaien hier niet.
    @MockitoBean private EventClient eventClient;
    @MockitoBean private UserClient userClient;

    @Test
    void application_starts_connectsToMySql(@Autowired DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(5)).isTrue();
        }
    }

    @Test
    void registration_createGetApproveAndCreateAgain_isStoredInDatabase(
            @Autowired MockMvc mockMvc,
            @Autowired JsonMapper jsonMapper,
            @Autowired RegistrationRepository registrationRepository)
            throws Exception {
        UserResponse volunteer =
                new UserResponse(VOLUNTEER_EMAIL, "Test Vrijwilliger", null, null, "VOLUNTEER");
        when(userClient.getCurrentUser(VOLUNTEER_EMAIL)).thenReturn(volunteer);
        when(userClient.getCurrentUser(ORGANIZER_EMAIL))
                .thenReturn(
                        new UserResponse(ORGANIZER_EMAIL, "Organisator", null, null, "ORGANIZER"));
        when(userClient.getUsers(List.of(VOLUNTEER_EMAIL))).thenReturn(List.of(volunteer));
        ShiftResponse shift = new ShiftResponse("shift-id", "Afbraak", START_TIME, END_TIME, 1);
        when(eventClient.getEvent("event-id"))
                .thenReturn(new EventResponse("event-id", "Zomerfestival", List.of(shift)));

        // Kandidaat stellen
        String createdJson =
                mockMvc.perform(
                                post("/api/registrations")
                                        .header(HEADER, VOLUNTEER_EMAIL)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(BODY))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.status").value("PENDING"))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        RegistrationResponse created =
                jsonMapper.readValue(createdJson, RegistrationResponse.class);

        // Opvragen: dezelfde gegevens komen terug uit de databank
        String listJson =
                mockMvc.perform(get("/api/registrations").header(HEADER, VOLUNTEER_EMAIL))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(jsonMapper.readValue(listJson, RegistrationResponse[].class))
                .containsExactly(created);

        // Goedkeuren
        mockMvc.perform(
                        put("/api/registrations/{id}", created.getId())
                                .header(HEADER, ORGANIZER_EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"status\": \"APPROVED\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.volunteer.name").value("Test Vrijwilliger"));

        // Nog eens kandidaat stellen
        mockMvc.perform(
                        post("/api/registrations")
                                .header(HEADER, VOLUNTEER_EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Already registered for this shift"));

        // Nakijken in de databank
        Registration saved = registrationRepository.findById(created.getId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(RegistrationStatus.APPROVED);
        assertThat(saved.getShiftName()).isEqualTo("Afbraak");
        assertThat(saved.getStartTime()).isEqualTo(START_TIME);
        assertThat(saved.getEndTime()).isEqualTo(END_TIME);
        assertThat(registrationRepository.findByVolunteerEmail(VOLUNTEER_EMAIL)).hasSize(1);
    }
}
