package fact.it.eventservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.eventservice.client.UserClient;
import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.LocationDto;
import fact.it.eventservice.dto.ShiftRequest;
import fact.it.eventservice.dto.ShiftResponse;
import fact.it.eventservice.dto.UserResponse;
import fact.it.eventservice.mapper.EventMapper;
import fact.it.eventservice.model.Event;
import fact.it.eventservice.model.Location;
import fact.it.eventservice.model.Shift;
import fact.it.eventservice.repository.EventRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    private static final String USER_EMAIL = "organisator@example.com";
    private static final LocalDate START_DATE = LocalDate.of(2027, 7, 10);
    private static final LocalDateTime START_TIME = LocalDateTime.of(2027, 7, 10, 18, 0);

    @Mock private EventRepository eventRepository;
    @Mock private UserClient userClient;

    private final List<String> shiftIdsWhenSaved = new ArrayList<>();

    private EventServiceImpl eventService;

    @BeforeEach
    void setUp() {
        eventService = new EventServiceImpl(eventRepository, new EventMapper(), userClient);
    }

    @Test
    void getEvents_eventsExist_returnsAllEvents() {
        // Arrange
        when(eventRepository.findAll())
                .thenReturn(List.of(event("1", "Zomerfestival"), event("2", "Buurtloop")));

        // Act
        List<EventResponse> events = eventService.getEvents();

        // Assert
        assertThat(events).extracting(EventResponse::getId).containsExactly("1", "2");
        assertThat(events)
                .extracting(EventResponse::getName)
                .containsExactly("Zomerfestival", "Buurtloop");
    }

    @Test
    void getEvents_noEvents_returnsEmptyList() {
        // Arrange
        when(eventRepository.findAll()).thenReturn(List.of());

        // Act
        List<EventResponse> events = eventService.getEvents();

        // Assert
        assertThat(events).isEmpty();
    }

    @Test
    void getEvent_eventExists_returnsEvent() {
        // Arrange
        when(eventRepository.findById("1")).thenReturn(Optional.of(event("1", "Zomerfestival")));

        // Act
        EventResponse event = eventService.getEvent("1");

        // Assert
        assertThat(event.getId()).isEqualTo("1");
        assertThat(event.getName()).isEqualTo("Zomerfestival");
    }

    @Test
    void getEvent_eventDoesNotExist_throwsNotFound() {
        // Arrange
        when(eventRepository.findById("1")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> eventService.getEvent("1"))
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                            assertThat(exception.getReason()).isEqualTo("Event not found");
                        });
    }

    @Test
    void createEvent_validRequest_savesEventAndReturnsIt() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        givenSaveSucceeds();
        EventRequest request = validRequest();

        // Act
        EventResponse response = eventService.createEvent(USER_EMAIL, request);

        // Assert
        assertThat(response.getId()).isEqualTo("event-id");
        assertThat(response.getName()).isEqualTo("Zomerfestival");
        assertThat(response.getStartDate()).isEqualTo(request.getStartDate());
        assertThat(response.getEndDate()).isEqualTo(request.getEndDate());
        assertThat(response.getShifts())
                .extracting(ShiftResponse::getName)
                .containsExactly("Bar", "Afbraak");
    }

    @Test
    void createEvent_twoShifts_givesEachShiftItsOwnIdBeforeSaving() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        givenSaveSucceeds();

        // Act
        EventResponse response = eventService.createEvent(USER_EMAIL, validRequest());

        // Assert
        assertThat(shiftIdsWhenSaved).hasSize(2).doesNotContainNull().doesNotHaveDuplicates();
        assertThat(response.getShifts())
                .extracting(ShiftResponse::getId)
                .containsExactlyElementsOf(shiftIdsWhenSaved);
    }

    @Test
    void createEvent_userIsVolunteer_throwsForbidden() {
        // Arrange
        givenUserWithRole("VOLUNTEER");

        // Act & Assert
        assertCreateFails(
                validRequest(), HttpStatus.FORBIDDEN, "Only organizers can create events");
    }

    @Test
    void createEvent_userHasNoProfile_throwsForbidden() {
        // Arrange
        when(userClient.getCurrentUser(USER_EMAIL)).thenReturn(null);

        // Act & Assert
        assertCreateFails(
                validRequest(), HttpStatus.FORBIDDEN, "Only organizers can create events");
    }

    @Test
    void createEvent_volunteerWithInvalidDates_throwsForbidden() {
        // Arrange
        givenUserWithRole("VOLUNTEER");
        EventRequest request = validRequest();
        request.setEndDate(START_DATE.minusDays(1));

        // Act & Assert
        assertCreateFails(request, HttpStatus.FORBIDDEN, "Only organizers can create events");
    }

    @Test
    void createEvent_endDateEqualsStartDate_savesEvent() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        givenSaveSucceeds();
        EventRequest request = validRequest();
        request.setEndDate(START_DATE);

        // Act
        EventResponse response = eventService.createEvent(USER_EMAIL, request);

        // Assert
        assertThat(response.getEndDate()).isEqualTo(START_DATE);
        verify(eventRepository).save(any());
    }

    @Test
    void createEvent_endDateOneDayBeforeStartDate_throwsBadRequest() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        EventRequest request = validRequest();
        request.setEndDate(START_DATE.minusDays(1));

        // Act & Assert
        assertCreateFails(request, HttpStatus.BAD_REQUEST, "End date cannot be before start date");
    }

    @Test
    void createEvent_shiftEndsAfterMidnight_savesEvent() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        givenSaveSucceeds();
        LocalDateTime afterMidnight = LocalDateTime.of(2027, 7, 11, 2, 0);
        EventRequest request = validRequest();
        request.getShifts().get(0).setEndTime(afterMidnight);

        // Act
        EventResponse response = eventService.createEvent(USER_EMAIL, request);

        // Assert
        assertThat(response.getShifts().get(0).getEndTime()).isEqualTo(afterMidnight);
        verify(eventRepository).save(any());
    }

    @Test
    void createEvent_shiftEndTimeEqualsStartTime_throwsBadRequest() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        EventRequest request = validRequest();
        request.getShifts().get(0).setEndTime(START_TIME);

        // Act & Assert
        assertCreateFails(
                request, HttpStatus.BAD_REQUEST, "Shift end time must be after start time");
    }

    @Test
    void createEvent_secondShiftEndsBeforeItStarts_throwsBadRequest() {
        // Arrange
        givenUserWithRole("ORGANIZER");
        EventRequest request = validRequest();
        ShiftRequest secondShift = request.getShifts().get(1);
        secondShift.setEndTime(secondShift.getStartTime().minusHours(1));

        // Act & Assert
        assertCreateFails(
                request, HttpStatus.BAD_REQUEST, "Shift end time must be after start time");
    }

    @Test
    void createEvent_userServiceUnavailable_passesErrorOnUnchanged() {
        // Arrange
        ResponseStatusException unavailable =
                new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable");
        when(userClient.getCurrentUser(USER_EMAIL)).thenThrow(unavailable);

        // Act & Assert
        assertThatThrownBy(() -> eventService.createEvent(USER_EMAIL, validRequest()))
                .isSameAs(unavailable);
        verify(eventRepository, never()).save(any());
    }

    private void assertCreateFails(EventRequest request, HttpStatus status, String reason) {
        assertThatThrownBy(() -> eventService.createEvent(USER_EMAIL, request))
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode()).isEqualTo(status);
                            assertThat(exception.getReason()).isEqualTo(reason);
                        });
        verify(eventRepository, never()).save(any());
    }

    private void givenUserWithRole(String role) {
        when(userClient.getCurrentUser(USER_EMAIL))
                .thenReturn(UserResponse.builder().email(USER_EMAIL).role(role).build());
    }

    // Onthoudt de id's op het moment van bewaren, en geeft het project een id zoals MongoDB.
    private void givenSaveSucceeds() {
        when(eventRepository.save(any()))
                .thenAnswer(
                        invocation -> {
                            Event event = invocation.getArgument(0);
                            event.getShifts()
                                    .forEach(shift -> shiftIdsWhenSaved.add(shift.getId()));
                            event.setId("event-id");
                            return event;
                        });
    }

    private EventRequest validRequest() {
        return EventRequest.builder()
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(
                        LocationDto.builder()
                                .name("Stadspark")
                                .postalCode("2300")
                                .city("Turnhout")
                                .build())
                .startDate(START_DATE)
                .endDate(START_DATE.plusDays(1))
                .contactEmail(USER_EMAIL)
                .shifts(
                        List.of(
                                shiftRequest("Bar", START_TIME),
                                shiftRequest("Afbraak", START_TIME.plusDays(1))))
                .build();
    }

    private ShiftRequest shiftRequest(String name, LocalDateTime startTime) {
        return ShiftRequest.builder()
                .name(name)
                .startTime(startTime)
                .endTime(startTime.plusHours(4))
                .helpersNeeded(5)
                .build();
    }

    private Event event(String id, String name) {
        return Event.builder()
                .id(id)
                .name(name)
                .location(Location.builder().name("Stadspark").build())
                .shifts(List.of(Shift.builder().id("shift-" + id).name("Bar").build()))
                .build();
    }
}
