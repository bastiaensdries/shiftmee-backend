package fact.it.registrationservice.client;

import fact.it.registrationservice.dto.EventResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class EventClient {

    private final WebClient webClient;
    private final String eventServiceBaseUrl;

    // Zelf uitgeschreven: @RequiredArgsConstructor neemt @Value niet over.
    public EventClient(
            WebClient webClient, @Value("${eventservice.baseurl}") String eventServiceBaseUrl) {
        this.webClient = webClient;
        this.eventServiceBaseUrl = eventServiceBaseUrl;
    }

    // Geeft null terug als het project niet bestaat.
    public EventResponse getEvent(String eventId) {
        return webClient
                .get()
                .uri("http://" + eventServiceBaseUrl + "/api/events/{id}", eventId)
                .retrieve()
                .bodyToMono(EventResponse.class)
                .onErrorComplete(WebClientResponseException.NotFound.class)
                .onErrorMap(
                        WebClientException.class,
                        exception ->
                                new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "Event service is unavailable"))
                .block();
    }
}
