package fact.it.eventservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fact.it.eventservice.dto.UserResponse;
import java.net.ConnectException;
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

class UserClientTest {

    private static final String BASE_URL = "user-service:8082";
    private static final String USER_EMAIL = "organisator@example.com";
    private static final String USER_JSON =
            """
            {
              "id": 1,
              "email": "organisator@example.com",
              "name": "Organisator",
              "phone": null,
              "imageUrl": null,
              "role": "ORGANIZER"
            }
            """;

    @Test
    void getCurrentUser_sendsGetRequestWithUserEmailHeader() {
        // Arrange
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        UserClient userClient =
                userClient(
                        request -> {
                            sentRequest.set(request);
                            return Mono.just(userFound());
                        });

        // Act
        userClient.getCurrentUser(USER_EMAIL);

        // Assert
        ClientRequest request = sentRequest.get();
        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.url()).hasToString("http://user-service:8082/api/users/me");
        assertThat(request.headers().get("X-User-Email")).containsExactly(USER_EMAIL);
    }

    @Test
    void getCurrentUser_userExists_returnsEmailAndRole() {
        // Arrange
        UserClient userClient = userClient(request -> Mono.just(userFound()));

        // Act
        UserResponse user = userClient.getCurrentUser(USER_EMAIL);

        // Assert
        assertThat(user.getEmail()).isEqualTo(USER_EMAIL);
        assertThat(user.getRole()).isEqualTo("ORGANIZER");
    }

    @Test
    void getCurrentUser_userNotFound_returnsNull() {
        // Arrange
        UserClient userClient = userClient(request -> Mono.just(status(HttpStatus.NOT_FOUND)));

        // Act
        UserResponse user = userClient.getCurrentUser(USER_EMAIL);

        // Assert
        assertThat(user).isNull();
    }

    @Test
    void getCurrentUser_userServiceReturnsError_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient =
                userClient(request -> Mono.just(status(HttpStatus.INTERNAL_SERVER_ERROR)));

        // Act & Assert
        assertThrowsServiceUnavailable(userClient);
    }

    @Test
    void getCurrentUser_userServiceUnreachable_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient =
                userClient(
                        request ->
                                Mono.error(
                                        new WebClientRequestException(
                                                new ConnectException("Connection refused"),
                                                request.method(),
                                                request.url(),
                                                request.headers())));

        // Act & Assert
        assertThrowsServiceUnavailable(userClient);
    }

    private void assertThrowsServiceUnavailable(UserClient userClient) {
        assertThatThrownBy(() -> userClient.getCurrentUser(USER_EMAIL))
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode())
                                    .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                            assertThat(exception.getReason())
                                    .isEqualTo("User service is unavailable");
                        });
    }

    private UserClient userClient(ExchangeFunction exchangeFunction) {
        WebClient webClient = WebClient.builder().exchangeFunction(exchangeFunction).build();
        return new UserClient(webClient, BASE_URL);
    }

    private ClientResponse userFound() {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(USER_JSON)
                .build();
    }

    private ClientResponse status(HttpStatus status) {
        return ClientResponse.create(status).build();
    }
}
