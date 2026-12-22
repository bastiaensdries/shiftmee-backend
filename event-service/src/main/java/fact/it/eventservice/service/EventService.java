package fact.it.eventservice.service;

import fact.it.eventservice.dto.EventRequest;
import fact.it.eventservice.dto.EventResponse;
import java.util.List;

public interface EventService {

    List<EventResponse> getEvents();

    EventResponse getEvent(String id);

    EventResponse createEvent(String userEmail, EventRequest request);
}
