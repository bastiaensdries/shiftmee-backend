package fact.it.apigateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.apigateway.exception.ErrorResponseWriter;
import java.net.InetSocketAddress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

class RateLimitFilterTest {

    private static final int LIMIT = 2;

    private final RateLimitFilter filter =
            new RateLimitFilter(LIMIT, new ErrorResponseWriter(new JsonMapper()));
    private final GatewayFilterChain chain = mock(GatewayFilterChain.class);

    @BeforeEach
    void setUp() {
        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    @Test
    void filter_limitReached_returnsTooManyRequestsAndStops() {
        // Arrange
        send("a@example.com", "10.0.0.1");
        send("a@example.com", "10.0.0.1");

        // Act
        MockServerWebExchange blocked = send("a@example.com", "10.0.0.1");

        // Assert
        assertThat(blocked.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(blocked.getResponse().getBodyAsString().block())
                .isEqualTo("{\"message\":\"Too many requests\"}");
        verify(chain, times(LIMIT)).filter(any());
    }

    @Test
    void filter_otherEmailOnSameAddress_hasOwnLimit() {
        // Arrange
        send("a@example.com", "10.0.0.1");
        send("a@example.com", "10.0.0.1");

        // Act
        MockServerWebExchange other = send("b@example.com", "10.0.0.1");

        // Assert
        assertThat(other.getResponse().getStatusCode()).isNull();
        verify(chain).filter(other);
    }

    @Test
    void filter_sameEmailOnOtherAddress_sharesLimit() {
        // Arrange
        send("a@example.com", "10.0.0.1");
        send("a@example.com", "10.0.0.2");

        // Act
        MockServerWebExchange blocked = send("a@example.com", "10.0.0.3");

        // Assert
        assertThat(blocked.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void filter_noLogin_countsPerConnectionAddressAndIgnoresForwardedFor() {
        // Arrange
        send(null, "10.0.0.1");
        send(null, "10.0.0.1");

        // Act
        MockServerWebExchange blocked = send(null, "10.0.0.1");
        MockServerWebExchange other = send(null, "10.0.0.2");

        // Assert
        assertThat(blocked.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(other.getResponse().getStatusCode()).isNull();
        verify(chain).filter(other);
    }

    @Test
    void getOrder_always_runsAfterUserEmailFilter() {
        assertThat(filter.getOrder()).isGreaterThan(new UserEmailFilter().getOrder());
    }

    // Elk verzoek kiest een andere X-Forwarded-For, zoals iemand die de grens wil omzeilen.
    private MockServerWebExchange send(String email, String address) {
        MockServerHttpRequest.BaseBuilder<?> request =
                MockServerHttpRequest.get("/events")
                        .remoteAddress(new InetSocketAddress(address, 50000))
                        .header("X-Forwarded-For", "192.0.2." + System.nanoTime() % 250);
        if (email != null) {
            request.header("X-User-Email", email);
        }
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        filter.filter(exchange, chain).block();
        return exchange;
    }
}
