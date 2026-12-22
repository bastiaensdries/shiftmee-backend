package fact.it.eventservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.eventservice.client.UserClient;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.dto.ShiftResponse;
import fact.it.eventservice.dto.UserResponse;
import fact.it.eventservice.model.Event;
import fact.it.eventservice.repository.EventRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class EventServiceApplicationIT {

    private static final String EMAIL = "organisator@example.com";

    @Container @ServiceConnection
    static final MongoDBContainer MONGODB = new MongoDBContainer("mongo:8");

    // De user-service draait hier niet.
    @MockitoBean private UserClient userClient;

    // De driver verbindt pas bij het eerste gebruik, dus opstarten alleen bewijst niets.
    @Test
    void application_starts_connectsToMongoDb(@Autowired MongoTemplate mongoTemplate) {
        Document result = mongoTemplate.executeCommand("{ ping: 1 }");

        assertThat(result.get("ok")).isEqualTo(1.0);
    }

    @Test
    void application_starts_savesExampleEvents(@Autowired EventRepository eventRepository) {
        // Act
        List<Event> events = eventRepository.findAll();

        // Assert
        assertThat(events).extracting(Event::getName).contains("Zomerfestival", "Buurtloop");
    }

    @Test
    void event_createAndGet_isStoredInDatabase(
            @Autowired MockMvc mockMvc, @Autowired JsonMapper jsonMapper) throws Exception {
        when(userClient.getCurrentUser(EMAIL))
                .thenReturn(UserResponse.builder().email(EMAIL).role("ORGANIZER").build());

        // Aanmaken, met een tweede shift die na middernacht eindigt
        String createdJson =
                mockMvc.perform(
                                post("/api/events")
                                        .header("X-User-Email", EMAIL)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                """
                                                {
                                                  "name": "Kerstmarkt",
                                                  "description": "Kerstmarkt op het plein",
                                                  "location": {
                                                    "name": "Grote Markt",
                                                    "postalCode": "2300",
                                                    "city": "Turnhout"
                                                  },
                                                  "startDate": "2027-12-18",
                                                  "endDate": "2027-12-19",
                                                  "contactEmail": "organisator@example.com",
                                                  "shifts": [
                                                    {
                                                      "name": "Opbouw",
                                                      "startTime": "2027-12-18T09:00:00",
                                                      "endTime": "2027-12-18T12:00:00",
                                                      "helpersNeeded": 4
                                                    },
                                                    {
                                                      "name": "Afbraak",
                                                      "startTime": "2027-12-19T22:00:00",
                                                      "endTime": "2027-12-20T01:30:00",
                                                      "helpersNeeded": 6
                                                    }
                                                  ]
                                                }
                                                """))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        EventResponse created = jsonMapper.readValue(createdJson, EventResponse.class);
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getShifts())
                .extracting(ShiftResponse::getId)
                .doesNotContainNull()
                .doesNotHaveDuplicates();

        // Opvragen via de id
        String foundJson =
                mockMvc.perform(get("/api/events/{id}", created.getId()))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        EventResponse found = jsonMapper.readValue(foundJson, EventResponse.class);
        assertThat(found.getName()).isEqualTo("Kerstmarkt");
        assertThat(found.getStartDate()).isEqualTo(LocalDate.of(2027, 12, 18));
        assertThat(found.getEndDate()).isEqualTo(LocalDate.of(2027, 12, 19));
        assertThat(found.getShifts())
                .extracting(ShiftResponse::getStartTime)
                .containsExactly(
                        LocalDateTime.of(2027, 12, 18, 9, 0),
                        LocalDateTime.of(2027, 12, 19, 22, 0));
        assertThat(found.getShifts())
                .extracting(ShiftResponse::getEndTime)
                .containsExactly(
                        LocalDateTime.of(2027, 12, 18, 12, 0),
                        LocalDateTime.of(2027, 12, 20, 1, 30));
        // Vergelijkt alle velden, ook de id's van de shiften
        assertThat(found).isEqualTo(created);

        // Terugvinden in de lijst
        String listJson =
                mockMvc.perform(get("/api/events"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(jsonMapper.readValue(listJson, EventResponse[].class)).contains(created);
    }

    @Test
    void image_uploadAndGet_returnsSameBytes(
            @Autowired MockMvc mockMvc, @Autowired JsonMapper jsonMapper) throws Exception {
        byte[] data = {1, 2, 3, 4, 5};

        // Uploaden
        String uploadedJson =
                mockMvc.perform(
                                multipart("/api/images")
                                        .file(
                                                new MockMultipartFile(
                                                        "file", "foto.png", "image/png", data))
                                        .header("X-User-Email", EMAIL))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        ImageResponse uploaded = jsonMapper.readValue(uploadedJson, ImageResponse.class);

        // Opvragen
        mockMvc.perform(get("/api" + uploaded.getImageUrl()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(data));
    }

    @Test
    void application_starts_savesPhotoOfExampleEvent(
            @Autowired MockMvc mockMvc, @Autowired EventRepository eventRepository)
            throws Exception {
        // Arrange
        Event festival =
                eventRepository.findAll().stream()
                        .filter(event -> event.getName().equals("Zomerfestival"))
                        .findFirst()
                        .orElseThrow();
        byte[] photo = new ClassPathResource("images/zomerfestival.jpg").getContentAsByteArray();

        // Act and assert
        mockMvc.perform(get("/api" + festival.getImageUrl()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(photo));
    }
}
