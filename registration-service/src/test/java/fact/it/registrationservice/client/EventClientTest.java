package fact.it.registrationservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fact.it.registrationservice.dto.EventResponse;
import fact.it.registrationservice.dto.ShiftResponse;
import java.net.ConnectException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

class EventClientTest {

    private static final String BASE_URL = "event-service:8080";
    private static final String EVENT_JSON =
            """
            {
              "id": "event-id",
              "name": "Zomerfestival",
              "description": "Muziekfestival in het park",
              "startDate": "2027-07-10",
              "shifts": [
                {
                  "id": "shift-id",
                  "name": "Bar",
                  "startTime": "2027-07-10T18:00:00",
                  "endTime": "2027-07-10T22:00:00",
                  "helpersNeeded": 5,
                  "meetingPoint": "Infostand"
                }
              ]
            }
            """;

    @Test
    void getEvent_sendsGetRequestWithEventId() {
        // Arrange
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        EventClient eventClient =
                eventClient(
                        request -> {
                            sentRequest.set(request);
                            return Mono.just(eventFound());
                        });

        // Act
        eventClient.getEvent("event-id");

        // Assert
        ClientRequest request = sentRequest.get();
        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.url()).hasToString("http://event-service:8080/api/events/event-id");
    }

    @Test
    void getEvent_eventExists_returnsEventWithShifts() {
        // Arrange
        EventClient eventClient = eventClient(request -> Mono.just(eventFound()));

        // Act
        EventResponse event = eventClient.getEvent("event-id");

        // Assert
        ShiftResponse shift =
                new ShiftResponse(
                        "shift-id",
                        "Bar",
                        LocalDateTime.of(2027, 7, 10, 18, 0),
                        LocalDateTime.of(2027, 7, 10, 22, 0),
                        5);
        assertThat(event).isEqualTo(new EventResponse("event-id", "Zomerfestival", List.of(shift)));
    }

    @Test
    void getEvent_eventNotFound_returnsNull() {
        // Arrange
        EventClient eventClient = eventClient(status(HttpStatus.NOT_FOUND));

        // Act
        EventResponse event = eventClient.getEvent("event-id");

        // Assert
        assertThat(event).isNull();
    }

    @Test
    void getEvent_eventServiceReturnsError_throwsServiceUnavailable() {
        // Arrange
        EventClient eventClient = eventClient(status(HttpStatus.INTERNAL_SERVER_ERROR));

        // Act and assert
        assertThrowsServiceUnavailable(eventClient);
    }

    @Test
    void getEvent_eventServiceUnreachable_throwsServiceUnavailable() {
        // Arrange
        EventClient eventClient =
                eventClient(
                        request ->
                                Mono.error(
                                        new WebClientRequestException(
                                                new ConnectException("Connection refused"),
                                                request.method(),
                                                request.url(),
                                                request.headers())));

        // Act and assert
        assertThrowsServiceUnavailable(eventClient);
    }

    private void assertThrowsServiceUnavailable(EventClient eventClient) {
        assertThatThrownBy(() -> eventClient.getEvent("event-id"))
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode())
                                    .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                            assertThat(exception.getReason())
                                    .isEqualTo("Event service is unavailable");
                        });
    }

    private EventClient eventClient(ExchangeFunction exchangeFunction) {
        WebClient webClient = WebClient.builder().exchangeFunction(exchangeFunction).build();
        return new EventClient(webClient, BASE_URL);
    }

    private ClientResponse eventFound() {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(EVENT_JSON)
                .build();
    }

    private ExchangeFunction status(HttpStatus status) {
        return request -> Mono.just(ClientResponse.create(status).build());
    }
}
