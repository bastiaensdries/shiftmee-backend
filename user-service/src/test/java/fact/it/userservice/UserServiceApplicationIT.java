package fact.it.userservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import fact.it.userservice.repository.UserRepository;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest(properties = "organizer.email=" + UserServiceApplicationIT.ORGANIZER_EMAIL)
@AutoConfigureMockMvc
@Testcontainers
class UserServiceApplicationIT {

    private static final String HEADER = "X-User-Email";
    private static final String EMAIL = "vrijwilliger@example.com";
    static final String ORGANIZER_EMAIL = "eerste.organisator@example.com";

    @Container @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Test
    void application_starts_connectsToMySql(@Autowired DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(5)).isTrue();
        }
    }

    @Test
    void application_starts_savesFirstOrganizer(@Autowired UserRepository userRepository) {
        // Act
        User organizer = userRepository.findByEmail(ORGANIZER_EMAIL).orElseThrow();

        // Assert
        assertThat(organizer.getName()).isEqualTo("Organisator");
        assertThat(organizer.getRole()).isEqualTo(Role.ORGANIZER);
    }

    @Test
    void profile_createGetAndUpdate_isStoredInDatabase(
            @Autowired MockMvc mockMvc, @Autowired UserRepository userRepository) throws Exception {
        // Aanmaken
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        { "name": "Oude Naam", "phone": "0470 00 00 00" }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.role").value("VOLUNTEER"));

        // Opvragen
        mockMvc.perform(get("/api/users/me").header(HEADER, EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.name").value("Oude Naam"))
                .andExpect(jsonPath("$.phone").value("0470 00 00 00"));

        // Aanpassen, zonder telefoon: dat veld wordt leeg
        mockMvc.perform(
                        put("/api/users/me")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"name\": \"Nieuwe Naam\" }"))
                .andExpect(status().isOk());

        // Nakijken in de databank
        User saved = userRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Nieuwe Naam");
        assertThat(saved.getPhone()).isNull();
        assertThat(saved.getRole()).isEqualTo(Role.VOLUNTEER);
    }
}
