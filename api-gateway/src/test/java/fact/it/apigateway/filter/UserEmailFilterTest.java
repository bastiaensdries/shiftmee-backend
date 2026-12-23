package fact.it.apigateway.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class UserEmailFilterTest {

    private static final String EMAIL = "vrijwilliger@example.com";

    private final UserEmailFilter filter = new UserEmailFilter();
    private final GatewayFilterChain chain = mock(GatewayFilterChain.class);

    @BeforeEach
    void setUp() {
        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    @Test
    void filter_verifiedEmail_replacesHeaderWithEmailFromToken() {
        assertThat(forwardedEmails(exchange(token().claim("email_verified", true).build())))
                .containsExactly(EMAIL);
    }

    @Test
    void filter_unverifiedEmail_removesHeader() {
        assertThat(forwardedEmails(exchange(token().claim("email_verified", false).build())))
                .isEmpty();
    }

    @Test
    void filter_verificationMissing_removesHeader() {
        assertThat(forwardedEmails(exchange(token().build()))).isEmpty();
    }

    @Test
    void filter_noToken_removesHeader() {
        assertThat(forwardedEmails(forgedExchange())).isEmpty();
    }

    // Geeft de X-User-Email terug die de rest van de keten ziet, en controleert dat het verzoek
    // maar één keer vertrekt.
    private List<String> forwardedEmails(ServerWebExchange exchange) {
        filter.filter(exchange, chain).block();

        ArgumentCaptor<ServerWebExchange> forwarded =
                ArgumentCaptor.forClass(ServerWebExchange.class);
        verify(chain, times(1)).filter(forwarded.capture());
        return forwarded.getValue().getRequest().getHeaders().getOrEmpty("X-User-Email");
    }

    private static ServerWebExchange exchange(Jwt jwt) {
        return forgedExchange()
                .mutate()
                .principal(Mono.just(new JwtAuthenticationToken(jwt)))
                .build();
    }

    private static ServerWebExchange forgedExchange() {
        return MockServerWebExchange.from(
                MockServerHttpRequest.get("/users/me")
                        .header("X-User-Email", "organisator@example.com"));
    }

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("token").header("alg", "RS256").claim("email", EMAIL);
    }
}
