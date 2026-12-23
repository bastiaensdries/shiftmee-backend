package fact.it.apigateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Bepaalt wie de gebruiker is: enkel het token telt, nooit een meegestuurde X-User-Email. */
@Component
public class UserEmailFilter implements GlobalFilter, Ordered {

    static final String USER_EMAIL_HEADER = "X-User-Email";
    static final int ORDER = -20;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerWebExchange withoutEmail =
                exchange.mutate()
                        .request(
                                request ->
                                        request.headers(
                                                headers -> headers.remove(USER_EMAIL_HEADER)))
                        .build();

        return exchange.getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .map(JwtAuthenticationToken::getToken)
                .filter(jwt -> Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")))
                .mapNotNull(jwt -> jwt.getClaimAsString("email"))
                .map(email -> withEmail(withoutEmail, email))
                .defaultIfEmpty(withoutEmail)
                // Enkel hier: een tweede oproep zou het verzoek twee keer versturen.
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    private static ServerWebExchange withEmail(ServerWebExchange exchange, String email) {
        return exchange.mutate()
                .request(request -> request.header(USER_EMAIL_HEADER, email))
                .build();
    }
}
