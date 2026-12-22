package fact.it.eventservice.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import fact.it.eventservice.dto.LocationDto;
import fact.it.eventservice.dto.ShiftRequest;
import fact.it.eventservice.dto.ShiftResponse;
import fact.it.eventservice.model.Event;
import fact.it.eventservice.model.Location;
import fact.it.eventservice.model.Shift;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventMapperTest {

    private final EventMapper eventMapper = new EventMapper();

    @Test
    void toEntity_mapsAllFieldsAndLeavesIdsEmpty() {
        // Arrange
        EventRequest request = fullRequest();

        // Act
        Event event = eventMapper.toEntity(request);

        // Assert
        assertNull(event.getId());
        assertEquals("Zomerfestival", event.getName());
        assertEquals("Muziekfestival in het park", event.getDescription());
        assertEquals(LocalDate.of(2027, 7, 10), event.getStartDate());
        assertEquals(LocalDate.of(2027, 7, 11), event.getEndDate());
        assertEquals("organisator@example.com", event.getContactEmail());
        assertEquals("/images/event", event.getImageUrl());

        Location location = event.getLocation();
        assertEquals("Stadspark", location.getName());
        assertEquals("Parklaan 1", location.getStreet());
        assertEquals("2300", location.getPostalCode());
        assertEquals("Turnhout", location.getCity());

        List<Shift> shifts = event.getShifts();
        assertEquals(2, shifts.size());

        Shift first = shifts.get(0);
        assertNull(first.getId());
        assertEquals("Bar", first.getName());
        assertEquals("Drank uitschenken en glazen ophalen", first.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 10, 18, 0), first.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 10, 22, 0), first.getEndTime());
        assertEquals(5, first.getHelpersNeeded());
        assertEquals("Infostand", first.getMeetingPoint());
        assertEquals("/images/shift-1", first.getImageUrl());

        Shift second = shifts.get(1);
        assertNull(second.getId());
        assertEquals("Afbraak", second.getName());
        assertEquals("Tenten en tafels opruimen", second.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 11, 22, 0), second.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 12, 2, 0), second.getEndTime());
        assertEquals(8, second.getHelpersNeeded());
        assertEquals("Hoofdpodium", second.getMeetingPoint());
        assertEquals("/images/shift-2", second.getImageUrl());
    }

    @Test
    void toEntity_withNullOptionalFields_mapsNullOptionalFields() {
        // Arrange
        EventRequest request =
                EventRequest.builder()
                        .name("Zomerfestival")
                        .description("Muziekfestival in het park")
                        .location(
                                LocationDto.builder()
                                        .name("Stadspark")
                                        .postalCode("2300")
                                        .city("Turnhout")
                                        .build())
                        .startDate(LocalDate.of(2027, 7, 10))
                        .endDate(LocalDate.of(2027, 7, 11))
                        .contactEmail("organisator@example.com")
                        .shifts(
                                List.of(
                                        ShiftRequest.builder()
                                                .name("Bar")
                                                .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                                .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                                .helpersNeeded(5)
                                                .build(),
                                        ShiftRequest.builder()
                                                .name("Afbraak")
                                                .startTime(LocalDateTime.of(2027, 7, 11, 22, 0))
                                                .endTime(LocalDateTime.of(2027, 7, 12, 2, 0))
                                                .helpersNeeded(8)
                                                .build()))
                        .build();

        // Act
        Event event = eventMapper.toEntity(request);

        // Assert
        assertNull(event.getId());
        assertEquals("Zomerfestival", event.getName());
        assertEquals("Muziekfestival in het park", event.getDescription());
        assertEquals(LocalDate.of(2027, 7, 10), event.getStartDate());
        assertEquals(LocalDate.of(2027, 7, 11), event.getEndDate());
        assertEquals("organisator@example.com", event.getContactEmail());
        assertNull(event.getImageUrl());

        Location location = event.getLocation();
        assertEquals("Stadspark", location.getName());
        assertNull(location.getStreet());
        assertEquals("2300", location.getPostalCode());
        assertEquals("Turnhout", location.getCity());

        Shift first = event.getShifts().get(0);
        assertNull(first.getId());
        assertEquals("Bar", first.getName());
        assertNull(first.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 10, 18, 0), first.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 10, 22, 0), first.getEndTime());
        assertEquals(5, first.getHelpersNeeded());
        assertNull(first.getMeetingPoint());
        assertNull(first.getImageUrl());

        Shift second = event.getShifts().get(1);
        assertNull(second.getId());
        assertEquals("Afbraak", second.getName());
        assertNull(second.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 11, 22, 0), second.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 12, 2, 0), second.getEndTime());
        assertEquals(8, second.getHelpersNeeded());
        assertNull(second.getMeetingPoint());
        assertNull(second.getImageUrl());
    }

    @Test
    void toResponse_mapsAllFields() {
        // Arrange
        Event event = fullEvent();

        // Act
        EventResponse response = eventMapper.toResponse(event);

        // Assert
        assertEquals("event-id", response.getId());
        assertEquals("Zomerfestival", response.getName());
        assertEquals("Muziekfestival in het park", response.getDescription());
        assertEquals(LocalDate.of(2027, 7, 10), response.getStartDate());
        assertEquals(LocalDate.of(2027, 7, 11), response.getEndDate());
        assertEquals("organisator@example.com", response.getContactEmail());
        assertEquals("/images/event", response.getImageUrl());

        LocationDto location = response.getLocation();
        assertEquals("Stadspark", location.getName());
        assertEquals("Parklaan 1", location.getStreet());
        assertEquals("2300", location.getPostalCode());
        assertEquals("Turnhout", location.getCity());

        List<ShiftResponse> shifts = response.getShifts();
        assertEquals(2, shifts.size());

        ShiftResponse first = shifts.get(0);
        assertEquals("shift-1", first.getId());
        assertEquals("Bar", first.getName());
        assertEquals("Drank uitschenken en glazen ophalen", first.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 10, 18, 0), first.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 10, 22, 0), first.getEndTime());
        assertEquals(5, first.getHelpersNeeded());
        assertEquals("Infostand", first.getMeetingPoint());
        assertEquals("/images/shift-1", first.getImageUrl());

        ShiftResponse second = shifts.get(1);
        assertEquals("shift-2", second.getId());
        assertEquals("Afbraak", second.getName());
        assertEquals("Tenten en tafels opruimen", second.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 11, 22, 0), second.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 12, 2, 0), second.getEndTime());
        assertEquals(8, second.getHelpersNeeded());
        assertEquals("Hoofdpodium", second.getMeetingPoint());
        assertEquals("/images/shift-2", second.getImageUrl());
    }

    @Test
    void toResponse_withNullOptionalFields_mapsNullOptionalFields() {
        // Arrange
        Event event =
                Event.builder()
                        .id("event-id")
                        .name("Zomerfestival")
                        .description("Muziekfestival in het park")
                        .location(
                                Location.builder()
                                        .name("Stadspark")
                                        .postalCode("2300")
                                        .city("Turnhout")
                                        .build())
                        .startDate(LocalDate.of(2027, 7, 10))
                        .endDate(LocalDate.of(2027, 7, 11))
                        .contactEmail("organisator@example.com")
                        .shifts(
                                List.of(
                                        Shift.builder()
                                                .id("shift-1")
                                                .name("Bar")
                                                .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                                .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                                .helpersNeeded(5)
                                                .build(),
                                        Shift.builder()
                                                .id("shift-2")
                                                .name("Afbraak")
                                                .startTime(LocalDateTime.of(2027, 7, 11, 22, 0))
                                                .endTime(LocalDateTime.of(2027, 7, 12, 2, 0))
                                                .helpersNeeded(8)
                                                .build()))
                        .build();

        // Act
        EventResponse response = eventMapper.toResponse(event);

        // Assert
        assertEquals("event-id", response.getId());
        assertEquals("Zomerfestival", response.getName());
        assertEquals("Muziekfestival in het park", response.getDescription());
        assertEquals(LocalDate.of(2027, 7, 10), response.getStartDate());
        assertEquals(LocalDate.of(2027, 7, 11), response.getEndDate());
        assertEquals("organisator@example.com", response.getContactEmail());
        assertNull(response.getImageUrl());

        LocationDto location = response.getLocation();
        assertEquals("Stadspark", location.getName());
        assertNull(location.getStreet());
        assertEquals("2300", location.getPostalCode());
        assertEquals("Turnhout", location.getCity());

        ShiftResponse first = response.getShifts().get(0);
        assertEquals("shift-1", first.getId());
        assertEquals("Bar", first.getName());
        assertNull(first.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 10, 18, 0), first.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 10, 22, 0), first.getEndTime());
        assertEquals(5, first.getHelpersNeeded());
        assertNull(first.getMeetingPoint());
        assertNull(first.getImageUrl());

        ShiftResponse second = response.getShifts().get(1);
        assertEquals("shift-2", second.getId());
        assertEquals("Afbraak", second.getName());
        assertNull(second.getDescription());
        assertEquals(LocalDateTime.of(2027, 7, 11, 22, 0), second.getStartTime());
        assertEquals(LocalDateTime.of(2027, 7, 12, 2, 0), second.getEndTime());
        assertEquals(8, second.getHelpersNeeded());
        assertNull(second.getMeetingPoint());
        assertNull(second.getImageUrl());
    }

    private EventRequest fullRequest() {
        return EventRequest.builder()
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(
                        LocationDto.builder()
                                .name("Stadspark")
                                .street("Parklaan 1")
                                .postalCode("2300")
                                .city("Turnhout")
                                .build())
                .startDate(LocalDate.of(2027, 7, 10))
                .endDate(LocalDate.of(2027, 7, 11))
                .contactEmail("organisator@example.com")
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
                                        .imageUrl("/images/shift-1")
                                        .build(),
                                ShiftRequest.builder()
                                        .name("Afbraak")
                                        .description("Tenten en tafels opruimen")
                                        .startTime(LocalDateTime.of(2027, 7, 11, 22, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 12, 2, 0))
                                        .helpersNeeded(8)
                                        .meetingPoint("Hoofdpodium")
                                        .imageUrl("/images/shift-2")
                                        .build()))
                .build();
    }

    private Event fullEvent() {
        return Event.builder()
                .id("event-id")
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(
                        Location.builder()
                                .name("Stadspark")
                                .street("Parklaan 1")
                                .postalCode("2300")
                                .city("Turnhout")
                                .build())
                .startDate(LocalDate.of(2027, 7, 10))
                .endDate(LocalDate.of(2027, 7, 11))
                .contactEmail("organisator@example.com")
                .imageUrl("/images/event")
                .shifts(
                        List.of(
                                Shift.builder()
                                        .id("shift-1")
                                        .name("Bar")
                                        .description("Drank uitschenken en glazen ophalen")
                                        .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                        .helpersNeeded(5)
                                        .meetingPoint("Infostand")
                                        .imageUrl("/images/shift-1")
                                        .build(),
                                Shift.builder()
                                        .id("shift-2")
                                        .name("Afbraak")
                                        .description("Tenten en tafels opruimen")
                                        .startTime(LocalDateTime.of(2027, 7, 11, 22, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 12, 2, 0))
                                        .helpersNeeded(8)
                                        .meetingPoint("Hoofdpodium")
                                        .imageUrl("/images/shift-2")
                                        .build()))
                .build();
    }
}
