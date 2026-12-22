package fact.it.registrationservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fact.it.registrationservice.dto.UserResponse;
import java.net.ConnectException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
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
    private static final String AN_EMAIL = "an@example.com";
    private static final String BO_EMAIL = "bo+test@example.com";
    private static final String AN_JSON =
            """
            {
              "id": 1,
              "email": "an@example.com",
              "name": "An",
              "phone": "0470 00 00 00",
              "imageUrl": "/images/an",
              "role": "VOLUNTEER"
            }
            """;
    private static final String BO_JSON =
            """
            {
              "id": 2,
              "email": "bo+test@example.com",
              "name": "Bo",
              "phone": null,
              "imageUrl": null,
              "role": "VOLUNTEER"
            }
            """;

    @Test
    void getCurrentUser_sendsGetRequestWithUserEmailHeader() {
        // Arrange
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        UserClient userClient = userClient(answer(sentRequest, AN_JSON));

        // Act
        userClient.getCurrentUser(AN_EMAIL);

        // Assert
        ClientRequest request = sentRequest.get();
        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.url()).hasToString("http://user-service:8082/api/users/me");
        assertThat(request.headers().get("X-User-Email")).containsExactly(AN_EMAIL);
    }

    @Test
    void getCurrentUser_userExists_returnsProfile() {
        // Arrange
        UserClient userClient = userClient(answer(new AtomicReference<>(), AN_JSON));

        // Act
        UserResponse user = userClient.getCurrentUser(AN_EMAIL);

        // Assert
        assertThat(user)
                .isEqualTo(
                        new UserResponse(
                                AN_EMAIL, "An", "0470 00 00 00", "/images/an", "VOLUNTEER"));
    }

    @Test
    void getCurrentUser_userNotFound_returnsNull() {
        // Arrange
        UserClient userClient = userClient(status(HttpStatus.NOT_FOUND));

        // Act
        UserResponse user = userClient.getCurrentUser(AN_EMAIL);

        // Assert
        assertThat(user).isNull();
    }

    @Test
    void getCurrentUser_userServiceReturnsError_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient = userClient(status(HttpStatus.INTERNAL_SERVER_ERROR));

        // Act and assert
        assertThrowsServiceUnavailable(() -> userClient.getCurrentUser(AN_EMAIL));
    }

    @Test
    void getCurrentUser_userServiceUnreachable_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient = userClient(unreachable());

        // Act and assert
        assertThrowsServiceUnavailable(() -> userClient.getCurrentUser(AN_EMAIL));
    }

    // Zonder %2B leest de user-service een + als een spatie.
    @Test
    void getUsers_severalEmails_sendsEachEmailEncoded() {
        // Arrange
        AtomicReference<ClientRequest> sentRequest = new AtomicReference<>();
        UserClient userClient = userClient(answer(sentRequest, "[]"));

        // Act
        userClient.getUsers(List.of(AN_EMAIL, BO_EMAIL));

        // Assert
        ClientRequest request = sentRequest.get();
        assertThat(request.method()).isEqualTo(HttpMethod.GET);
        assertThat(request.url())
                .hasToString(
                        "http://user-service:8082/api/users"
                                + "?email=an%40example.com&email=bo%2Btest%40example.com");
    }

    @Test
    void getUsers_usersExist_returnsProfiles() {
        // Arrange
        UserClient userClient =
                userClient(answer(new AtomicReference<>(), "[" + AN_JSON + "," + BO_JSON + "]"));

        // Act
        List<UserResponse> users = userClient.getUsers(List.of(AN_EMAIL, BO_EMAIL));

        // Assert
        assertThat(users)
                .containsExactly(
                        new UserResponse(
                                AN_EMAIL, "An", "0470 00 00 00", "/images/an", "VOLUNTEER"),
                        new UserResponse(BO_EMAIL, "Bo", null, null, "VOLUNTEER"));
    }

    @Test
    void getUsers_userServiceReturnsError_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient = userClient(status(HttpStatus.INTERNAL_SERVER_ERROR));

        // Act and assert
        assertThrowsServiceUnavailable(() -> userClient.getUsers(List.of(AN_EMAIL)));
    }

    @Test
    void getUsers_userServiceUnreachable_throwsServiceUnavailable() {
        // Arrange
        UserClient userClient = userClient(unreachable());

        // Act and assert
        assertThrowsServiceUnavailable(() -> userClient.getUsers(List.of(AN_EMAIL)));
    }

    private void assertThrowsServiceUnavailable(ThrowingCallable call) {
        assertThatThrownBy(call)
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

    private ExchangeFunction answer(AtomicReference<ClientRequest> sentRequest, String json) {
        return request -> {
            sentRequest.set(request);
            return Mono.just(
                    ClientResponse.create(HttpStatus.OK)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(json)
                            .build());
        };
    }

    private ExchangeFunction status(HttpStatus status) {
        return request -> Mono.just(ClientResponse.create(status).build());
    }

    private ExchangeFunction unreachable() {
        return request ->
                Mono.error(
                        new WebClientRequestException(
                                new ConnectException("Connection refused"),
                                request.method(),
                                request.url(),
                                request.headers()));
    }
}
