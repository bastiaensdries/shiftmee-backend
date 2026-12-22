package fact.it.eventservice.client;

import fact.it.eventservice.dto.UserResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UserClient {

    private final WebClient webClient;
    private final String userServiceBaseUrl;

    // Zelf uitgeschreven: @RequiredArgsConstructor neemt @Value niet over.
    public UserClient(
            WebClient webClient, @Value("${userservice.baseurl}") String userServiceBaseUrl) {
        this.webClient = webClient;
        this.userServiceBaseUrl = userServiceBaseUrl;
    }

    // Geeft null terug als de gebruiker nog geen profiel heeft.
    public UserResponse getCurrentUser(String userEmail) {
        return webClient
                .get()
                .uri("http://" + userServiceBaseUrl + "/api/users/me")
                .header("X-User-Email", userEmail)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorComplete(WebClientResponseException.NotFound.class)
                .onErrorMap(
                        WebClientException.class,
                        exception ->
                                new ResponseStatusException(
                                        HttpStatus.SERVICE_UNAVAILABLE,
                                        "User service is unavailable"))
                .block();
    }
}
