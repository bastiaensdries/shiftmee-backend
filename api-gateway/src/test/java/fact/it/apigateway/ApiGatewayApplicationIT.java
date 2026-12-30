package fact.it.apigateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "management.server.port=0")
class ApiGatewayApplicationIT {

    private static final String EMAIL = "vrijwilliger@example.com";
    private static final String FORGED_EMAIL = "organisator@example.com";
    private static final String ISSUER = "https://accounts.google.com";
    private static final String CLIENT_ID = "test-client-id";
    private static final String NOT_LOGGED_IN = "{\"message\":\"Not logged in\"}";

    // Beide sleutels hebben dezelfde id: enkel de handtekening verraadt de valse.
    private static final RSAKey GOOGLE_KEY = generateKey();
    private static final RSAKey OTHER_KEY = generateKey();

    // Alles wat bij een nagemaakte service aankomt: naam, methode, pad en X-User-Email.
    private static final List<String> RECEIVED = new CopyOnWriteArrayList<>();

    private static final HttpServer EVENT_SERVICE = startService("event-service");
    private static final HttpServer REGISTRATION_SERVICE = startService("registration-service");
    private static final HttpServer USER_SERVICE = startService("user-service");
    private static final HttpServer GOOGLE_KEYS = startKeyServer();

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;

    @Value("${local.management.port}")
    private int managementPort;

    @DynamicPropertySource
    static void serviceAddresses(DynamicPropertyRegistry registry) {
        registry.add("EVENT_SERVICE_BASEURL", () -> address(EVENT_SERVICE));
        registry.add("REGISTRATION_SERVICE_BASEURL", () -> address(REGISTRATION_SERVICE));
        registry.add("USER_SERVICE_BASEURL", () -> address(USER_SERVICE));
        registry.add("GOOGLE_CLIENT_ID", () -> CLIENT_ID);
        registry.add(
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> "http://" + address(GOOGLE_KEYS));
    }

    @BeforeEach
    void setUp() {
        RECEIVED.clear();
    }

    @AfterAll
    static void stopServices() {
        EVENT_SERVICE.stop(0);
        REGISTRATION_SERVICE.stop(0);
        USER_SERVICE.stop(0);
        GOOGLE_KEYS.stop(0);
    }

    @Test
    void application_starts_gatewayIsActive(@Autowired ApplicationContext context) {
        assertThat(context.getBeansOfType(RouteLocator.class)).isNotEmpty();
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({
        "GET, /events, event-service, /api/events",
        "POST, /events, event-service, /api/events",
        "GET, /images/1, event-service, /api/images/1",
        "POST, /images, event-service, /api/images",
        "GET, /registrations, registration-service, /api/registrations",
        "POST, /registrations, registration-service, /api/registrations",
        "PUT, /registrations/1, registration-service, /api/registrations/1",
        "GET, /users/me, user-service, /api/users/me",
        "POST, /users, user-service, /api/users",
        "PUT, /users/me, user-service, /api/users/me"
    })
    void request_validToken_reachesServiceOnceWithEmailFromToken(
            String method, String path, String service, String servicePath) throws Exception {
        // Act
        HttpResponse<String> response = send(method, path, validToken(EMAIL));

        // Assert
        String expected = String.join(" ", service, method, servicePath, EMAIL);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(expected);
        assertThat(RECEIVED).containsExactly(expected);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"/events, /api/events", "/images/1, /api/images/1"})
    void request_openEndpointWithoutToken_reachesServiceWithoutUserEmail(
            String path, String servicePath) throws Exception {
        // Act
        HttpResponse<String> response = send("GET", path, null);

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(RECEIVED).containsExactly("event-service GET " + servicePath + " null");
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({
        "POST, /events",
        "POST, /images",
        "GET, /registrations",
        "POST, /registrations",
        "PUT, /registrations/1",
        "GET, /users/me",
        "POST, /users",
        "PUT, /users/me"
    })
    void request_protectedEndpointWithoutToken_returnsUnauthorized(String method, String path)
            throws Exception {
        // Act
        HttpResponse<String> response = send(method, path, null);

        // Assert
        assertNotLoggedIn(response);
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("invalidTokens")
    void request_invalidToken_returnsUnauthorized(String reason, String path, String token)
            throws Exception {
        // Act
        HttpResponse<String> response = send("GET", path, token);

        // Assert
        assertNotLoggedIn(response);
    }

    static Stream<Arguments> invalidTokens() {
        Instant valid = Instant.now().plusSeconds(3600);
        Instant expired = Instant.now().minusSeconds(3600);
        // Ook op een open endpoint geeft een ongeldig token 401.
        return Stream.of("/users/me", "/events")
                .flatMap(
                        path ->
                                Stream.of(
                                        Arguments.of(
                                                "wrong signature",
                                                path,
                                                token(OTHER_KEY, ISSUER, CLIENT_ID, valid, true)),
                                        Arguments.of(
                                                "wrong issuer",
                                                path,
                                                token(
                                                        GOOGLE_KEY,
                                                        "https://example.com",
                                                        CLIENT_ID,
                                                        valid,
                                                        true)),
                                        Arguments.of(
                                                "wrong client id",
                                                path,
                                                token(GOOGLE_KEY, ISSUER, "other", valid, true)),
                                        Arguments.of(
                                                "expired",
                                                path,
                                                token(
                                                        GOOGLE_KEY,
                                                        ISSUER,
                                                        CLIENT_ID,
                                                        expired,
                                                        true)),
                                        Arguments.of("no token at all", path, "nonsense")));
    }

    @Test
    void request_unverifiedEmail_reachesServiceWithoutUserEmail() throws Exception {
        // Arrange
        String token = token(GOOGLE_KEY, ISSUER, CLIENT_ID, Instant.now().plusSeconds(3600), false);

        // Act
        send("GET", "/users/me", token);

        // Assert
        assertThat(RECEIVED).containsExactly("user-service GET /api/users/me null");
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({"GET, /events/1", "GET, /users?email=a@example.com", "DELETE, /events"})
    void request_otherEndpointWithToken_returnsNotFoundAndReachesNoService(
            String method, String path) throws Exception {
        // Act
        HttpResponse<String> response = send(method, path, validToken(EMAIL));

        // Assert
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(RECEIVED).isEmpty();
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({"GET, /events/1", "GET, /users?email=a@example.com", "DELETE, /events"})
    void request_otherEndpointWithoutToken_returnsUnauthorized(String method, String path)
            throws Exception {
        // Act
        HttpResponse<String> response = send(method, path, null);

        // Assert
        assertNotLoggedIn(response);
    }

    @Test
    void request_moreThanHundredPerMinute_returnsTooManyRequestsForThatUserOnly() throws Exception {
        // Arrange
        String token = validToken("veel-verzoeken@example.com");
        for (int i = 0; i < 100; i++) {
            assertThat(send("GET", "/events", token).statusCode()).isEqualTo(200);
        }

        // Act
        HttpResponse<String> response = send("GET", "/events", token);
        HttpResponse<String> otherUser =
                send("GET", "/events", validToken("ander-adres@example.com"));

        // Assert
        assertThat(response.statusCode()).isEqualTo(429);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/json");
        assertThat(response.body()).isEqualTo("{\"message\":\"Too many requests\"}");
        assertThat(otherUser.statusCode()).isEqualTo(200);
        // 100 van de eerste gebruiker en 1 van de andere: het 101e kwam niet aan.
        assertThat(RECEIVED).hasSize(101);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/actuator", "/actuator/health", "/actuator/prometheus"})
    void request_actuatorOnPublicPort_returnsUnauthorized(String path) throws Exception {
        // Act
        HttpResponse<String> response = send("GET", path, null);

        // Assert
        assertNotLoggedIn(response);
    }

    @Test
    void request_actuatorOnManagementPortWithoutToken_isOpen() throws Exception {
        // Arrange
        URI health = URI.create("http://localhost:" + managementPort + "/actuator/health");

        // Act
        HttpResponse<String> response =
                httpClient.send(
                        HttpRequest.newBuilder(health).build(),
                        HttpResponse.BodyHandlers.ofString());

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
    }

    private static void assertNotLoggedIn(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/json");
        assertThat(response.body()).isEqualTo(NOT_LOGGED_IN);
        assertThat(RECEIVED).isEmpty();
    }

    // Stuurt altijd een valse X-User-Email mee: die mag nooit bij een service aankomen.
    private HttpResponse<String> send(String method, String path, String token) throws Exception {
        HttpRequest.Builder request =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .method(method, HttpRequest.BodyPublishers.noBody())
                        .header("X-User-Email", FORGED_EMAIL);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String validToken(String email) {
        return token(GOOGLE_KEY, ISSUER, CLIENT_ID, Instant.now().plusSeconds(3600), email, true);
    }

    private static String token(
            RSAKey key, String issuer, String clientId, Instant expiresAt, boolean verified) {
        return token(key, issuer, clientId, expiresAt, EMAIL, verified);
    }

    private static String token(
            RSAKey key,
            String issuer,
            String clientId,
            Instant expiresAt,
            String email,
            boolean verified) {
        JWTClaimsSet claims =
                new JWTClaimsSet.Builder()
                        .subject("1")
                        .issuer(issuer)
                        .audience(clientId)
                        .issueTime(Date.from(expiresAt.minusSeconds(3600)))
                        .expirationTime(Date.from(expiresAt))
                        .claim("email", email)
                        .claim("email_verified", verified)
                        .build();
        SignedJWT jwt =
                new SignedJWT(
                        new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),
                        claims);
        try {
            jwt.sign(new RSASSASigner(key));
        } catch (JOSEException exception) {
            throw new IllegalStateException(exception);
        }
        return jwt.serialize();
    }

    private static RSAKey generateKey() {
        try {
            return new RSAKeyGenerator(2048).keyID("test-key").generate();
        } catch (JOSEException exception) {
            throw new IllegalStateException(exception);
        }
    }

    // Speelt Google: geeft enkel de publieke sleutel.
    private static HttpServer startKeyServer() {
        try {
            HttpServer server =
                    HttpServer.create(
                            new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            byte[] keys =
                    new JWKSet(GOOGLE_KEY.toPublicJWK())
                            .toString()
                            .getBytes(StandardCharsets.UTF_8);
            server.createContext(
                    "/",
                    exchange -> {
                        exchange.getResponseHeaders().add("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, keys.length);
                        exchange.getResponseBody().write(keys);
                        exchange.close();
                    });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static HttpServer startService(String name) {
        try {
            HttpServer server =
                    HttpServer.create(
                            new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext(
                    "/",
                    exchange -> {
                        String received =
                                String.join(
                                        " ",
                                        name,
                                        exchange.getRequestMethod(),
                                        exchange.getRequestURI().toString(),
                                        exchange.getRequestHeaders().getFirst("X-User-Email"));
                        RECEIVED.add(received);
                        byte[] body = received.getBytes(StandardCharsets.UTF_8);
                        exchange.sendResponseHeaders(200, body.length);
                        exchange.getResponseBody().write(body);
                        exchange.close();
                    });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static String address(HttpServer server) {
        return server.getAddress().getAddress().getHostAddress()
                + ":"
                + server.getAddress().getPort();
    }
}
