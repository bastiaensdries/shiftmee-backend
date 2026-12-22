package fact.it.eventservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.LocationDto;
import fact.it.eventservice.dto.ShiftRequest;
import fact.it.eventservice.dto.ShiftResponse;
import fact.it.eventservice.service.EventService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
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
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(EventController.class)
class EventControllerTest {

    private static final String HEADER = "X-User-Email";
    private static final String EMAIL = "organisator@example.com";
    private static final String VALID_BODY =
            """
            {
              "name": "Zomerfestival",
              "description": "Muziekfestival in het park",
              "location": {
                "name": "Stadspark",
                "street": "Parklaan 1",
                "postalCode": "2300",
                "city": "Turnhout"
              },
              "startDate": "2027-07-10",
              "endDate": "2027-07-11",
              "contactEmail": "organisator@example.com",
              "imageUrl": "/images/event",
              "shifts": [
                {
                  "name": "Bar",
                  "description": "Drank uitschenken en glazen ophalen",
                  "startTime": "2027-07-10T18:00:00",
                  "endTime": "2027-07-10T22:00:00",
                  "helpersNeeded": 5,
                  "meetingPoint": "Infostand"
                }
              ]
            }
            """;
    private static final String EVENT_JSON =
            """
            {
              "id": "event-id",
              "name": "Zomerfestival",
              "description": "Muziekfestival in het park",
              "location": {
                "name": "Stadspark",
                "street": "Parklaan 1",
                "postalCode": "2300",
                "city": "Turnhout"
              },
              "startDate": "2027-07-10",
              "endDate": "2027-07-11",
              "contactEmail": "organisator@example.com",
              "imageUrl": "/images/event",
              "shifts": [
                {
                  "id": "shift-id",
                  "name": "Bar",
                  "description": "Drank uitschenken en glazen ophalen",
                  "startTime": "2027-07-10T18:00:00",
                  "endTime": "2027-07-10T22:00:00",
                  "helpersNeeded": 5,
                  "meetingPoint": "Infostand",
                  "imageUrl": null
                }
              ]
            }
            """;

    private final MockMvc mockMvc;
    private final JsonMapper jsonMapper;

    @MockitoBean private EventService eventService;

    EventControllerTest(@Autowired MockMvc mockMvc, @Autowired JsonMapper jsonMapper) {
        this.mockMvc = mockMvc;
        this.jsonMapper = jsonMapper;
    }

    @Test
    void getEvents_withoutHeader_returnsOkWithEvents() throws Exception {
        // Arrange
        when(eventService.getEvents()).thenReturn(List.of(event()));

        // Act and assert
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(exactJson("[" + EVENT_JSON + "]"));
    }

    @Test
    void getEvent_withoutHeader_returnsOkWithEvent() throws Exception {
        // Arrange
        when(eventService.getEvent("event-id")).thenReturn(event());

        // Act and assert
        mockMvc.perform(get("/api/events/event-id"))
                .andExpect(status().isOk())
                .andExpect(exactJson(EVENT_JSON));
    }

    @Test
    void getEvent_eventDoesNotExist_returnsNotFound() throws Exception {
        // Arrange
        when(eventService.getEvent("event-id"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        // Act and assert
        mockMvc.perform(get("/api/events/event-id"))
                .andExpect(status().isNotFound())
                .andExpect(errorMessage("Event not found"));
    }

    @Test
    void createEvent_validRequest_returnsCreatedWithEvent() throws Exception {
        // Arrange
        when(eventService.createEvent(EMAIL, validRequest())).thenReturn(event());

        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(exactJson(EVENT_JSON));
    }

    @Test
    void createEvent_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(eventService);
    }

    @Test
    void createEvent_bodyIsNotJson_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ name"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Invalid request body"));
        verifyNoInteractions(eventService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    void createEvent_oneInvalidField_returnsBadRequest(
            String message, Consumer<EventRequest> makeInvalid) throws Exception {
        // Arrange
        EventRequest request = validRequest();
        makeInvalid.accept(request);

        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage(message));
        verifyNoInteractions(eventService);
    }

    @Test
    void createEvent_userIsNotOrganizer_returnsForbidden() throws Exception {
        // Arrange
        when(eventService.createEvent(any(), any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN, "Only organizers can create events"));

        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(errorMessage("Only organizers can create events"));
    }

    @Test
    void createEvent_userServiceUnavailable_returnsServiceUnavailable() throws Exception {
        // Arrange
        when(eventService.createEvent(any(), any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable"));

        // Act and assert
        mockMvc.perform(
                        post("/api/events")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(errorMessage("User service is unavailable"));
    }

    // Eén rij per regel uit de tabel "Validatie" in de taak, in dezelfde volgorde.
    private static Stream<Arguments> invalidRequests() {
        return Stream.of(
                invalidEvent("Name is required", event -> event.setName(" ")),
                invalidEvent(
                        "Name can be at most 100 characters",
                        event -> event.setName("a".repeat(101))),
                invalidEvent("Description is required", event -> event.setDescription(" ")),
                invalidEvent(
                        "Description can be at most 2000 characters",
                        event -> event.setDescription("a".repeat(2001))),
                invalidEvent("Location is required", event -> event.setLocation(null)),
                invalidEvent("Start date is required", event -> event.setStartDate(null)),
                invalidEvent("End date is required", event -> event.setEndDate(null)),
                invalidEvent("Contact email is required", event -> event.setContactEmail(" ")),
                invalidEvent("At least one shift is required", event -> event.setShifts(List.of())),
                invalidLocation("Location name is required", location -> location.setName(" ")),
                invalidLocation("Postal code is required", location -> location.setPostalCode(" ")),
                invalidLocation("City is required", location -> location.setCity(" ")),
                invalidShift("Shift name is required", shift -> shift.setName(" ")),
                invalidShift(
                        "Shift name can be at most 100 characters",
                        shift -> shift.setName("a".repeat(101))),
                invalidShift(
                        "Shift description can be at most 1000 characters",
                        shift -> shift.setDescription("a".repeat(1001))),
                invalidShift("Shift start time is required", shift -> shift.setStartTime(null)),
                invalidShift("Shift end time is required", shift -> shift.setEndTime(null)),
                invalidShift("At least one helper is needed", shift -> shift.setHelpersNeeded(0)));
    }

    private static Arguments invalidEvent(String message, Consumer<EventRequest> makeInvalid) {
        return Arguments.of(message, makeInvalid);
    }

    private static Arguments invalidLocation(String message, Consumer<LocationDto> makeInvalid) {
        return invalidEvent(message, event -> makeInvalid.accept(event.getLocation()));
    }

    private static Arguments invalidShift(String message, Consumer<ShiftRequest> makeInvalid) {
        return invalidEvent(message, event -> makeInvalid.accept(event.getShifts().get(0)));
    }

    // STRICT: er mogen ook geen extra velden in het antwoord staan.
    private static ResultMatcher exactJson(String json) {
        return content().json(json, JsonCompareMode.STRICT);
    }

    private static ResultMatcher errorMessage(String message) {
        return exactJson("{ \"message\": \"" + message + "\" }");
    }

    private static EventRequest validRequest() {
        return EventRequest.builder()
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(location())
                .startDate(LocalDate.of(2027, 7, 10))
                .endDate(LocalDate.of(2027, 7, 11))
                .contactEmail(EMAIL)
                .imageUrl("/images/event")
                .shifts(
                        List.of(
                                ShiftRequest.builder()
                                        .name("Bar")
                                        .description("Drank uitschenken en glazen ophalen")
                                        .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                        .helpersNeeded(5)
                                        .meetingPoint("Infostand")
                                        .build()))
                .build();
    }

    private static EventResponse event() {
        return EventResponse.builder()
                .id("event-id")
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(location())
                .startDate(LocalDate.of(2027, 7, 10))
                .endDate(LocalDate.of(2027, 7, 11))
                .contactEmail(EMAIL)
                .imageUrl("/images/event")
                .shifts(
                        List.of(
                                ShiftResponse.builder()
                                        .id("shift-id")
                                        .name("Bar")
                                        .description("Drank uitschenken en glazen ophalen")
                                        .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                        .helpersNeeded(5)
                                        .meetingPoint("Infostand")
                                        .build()))
                .build();
    }

    private static LocationDto location() {
        return LocationDto.builder()
                .name("Stadspark")
                .street("Parklaan 1")
                .postalCode("2300")
                .city("Turnhout")
                .build();
    }
}
