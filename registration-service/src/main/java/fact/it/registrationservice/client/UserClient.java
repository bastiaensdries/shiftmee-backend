package fact.it.registrationservice.client;

import fact.it.registrationservice.dto.UserResponse;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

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
                .onErrorMap(WebClientException.class, exception -> unavailable())
                .block();
    }

    // Niet oproepen met een lege lijst: dan geeft de user-service 400.
    public List<UserResponse> getUsers(List<String> emails) {
        // encode maakt van een + ook %2B, anders leest de user-service een spatie.
        String query =
                emails.stream()
                        .map(email -> "email=" + UriUtils.encode(email, StandardCharsets.UTF_8))
                        .collect(Collectors.joining("&"));
        return webClient
                .get()
                .uri(URI.create("http://" + userServiceBaseUrl + "/api/users?" + query))
                .retrieve()
                .bodyToFlux(UserResponse.class)
                .collectList()
                .onErrorMap(WebClientException.class, exception -> unavailable())
                .block();
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable");
    }
}
