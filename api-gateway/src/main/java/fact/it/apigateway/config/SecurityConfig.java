package fact.it.apigateway.config;

import fact.it.apigateway.exception.ErrorResponseWriter;
import org.springframework.boot.security.autoconfigure.actuate.web.reactive.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http, ErrorResponseWriter errorResponseWriter) {
        ServerAuthenticationEntryPoint notLoggedIn =
                (exchange, exception) ->
                        errorResponseWriter.write(
                                exchange, HttpStatus.UNAUTHORIZED, "Not logged in");

        return http
                // Geen cookies, dus geen CSRF. Anders geeft een POST zonder token 403.
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(
                        authorize ->
                                authorize
                                        // Prometheus heeft geen token. Dit geldt enkel op poort
                                        // 9083, op 8083 blijft /actuator gesloten.
                                        .matchers(EndpointRequest.toAnyEndpoint())
                                        .permitAll()
                                        .pathMatchers(HttpMethod.GET, "/events", "/images/**")
                                        .permitAll()
                                        .anyExchange()
                                        .authenticated())
                // De eerste is voor een ongeldig token, de tweede voor een ontbrekend token.
                .oauth2ResourceServer(
                        resourceServer ->
                                resourceServer
                                        .authenticationEntryPoint(notLoggedIn)
                                        .jwt(Customizer.withDefaults()))
                .exceptionHandling(handling -> handling.authenticationEntryPoint(notLoggedIn))
                .build();
    }
}
