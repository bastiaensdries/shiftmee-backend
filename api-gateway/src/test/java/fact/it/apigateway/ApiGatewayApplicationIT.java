package fact.it.apigateway;

import static org.assertj.core.api.Assertions.assertThat;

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
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApiGatewayApplicationIT {

    private static final String EMAIL = "vrijwilliger@example.com";

    // Alles wat bij een nagemaakte service aankomt: naam, methode, pad en X-User-Email.
    private static final List<String> RECEIVED = new CopyOnWriteArrayList<>();

    private static final HttpServer EVENT_SERVICE = startService("event-service");
    private static final HttpServer REGISTRATION_SERVICE = startService("registration-service");
    private static final HttpServer USER_SERVICE = startService("user-service");

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;

    @DynamicPropertySource
    static void serviceAddresses(DynamicPropertyRegistry registry) {
        registry.add("EVENT_SERVICE_BASEURL", () -> address(EVENT_SERVICE));
        registry.add("REGISTRATION_SERVICE_BASEURL", () -> address(REGISTRATION_SERVICE));
        registry.add("USER_SERVICE_BASEURL", () -> address(USER_SERVICE));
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
    void request_knownEndpoint_reachesServiceWithUserEmail(
            String method, String path, String service, String servicePath) throws Exception {
        // Act
        HttpResponse<String> response = send(method, path);

        // Assert
        String expected = String.join(" ", service, method, servicePath, EMAIL);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(expected);
        assertThat(RECEIVED).containsExactly(expected);
    }

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource({"GET, /events/1", "GET, /users?email=a@example.com", "DELETE, /events"})
    void request_otherEndpoint_returnsNotFoundAndReachesNoService(String method, String path)
            throws Exception {
        // Act
        HttpResponse<String> response = send(method, path);

        // Assert
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(RECEIVED).isEmpty();
    }

    private HttpResponse<String> send(String method, String path) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .method(method, HttpRequest.BodyPublishers.noBody())
                        .header("X-User-Email", EMAIL)
                        .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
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
