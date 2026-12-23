package fact.it.apigateway.filter;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import fact.it.apigateway.exception.ErrorResponseWriter;
import io.github.bucket4j.Bucket;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Geeft elke gebruiker een emmer met beurten, die na een minuut in één keer weer vol is. */
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final int requestsPerMinute;
    private final ErrorResponseWriter errorResponseWriter;

    // In het geheugen: er draait maar één gateway. Ongebruikte emmers verdwijnen vanzelf.
    private final Cache<String, Bucket> buckets =
            Caffeine.newBuilder().expireAfterAccess(Duration.ofMinutes(2)).build();

    public RateLimitFilter(
            @Value("${ratelimit.requests-per-minute}") int requestsPerMinute,
            ErrorResponseWriter errorResponseWriter) {
        this.requestsPerMinute = requestsPerMinute;
        this.errorResponseWriter = errorResponseWriter;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Bucket bucket = buckets.get(clientKey(exchange.getRequest()), key -> newBucket());
        if (bucket.tryConsume(1)) {
            return chain.filter(exchange);
        }
        return errorResponseWriter.write(
                exchange, HttpStatus.TOO_MANY_REQUESTS, "Too many requests");
    }

    @Override
    public int getOrder() {
        // Na UserEmailFilter, zodat X-User-Email te vertrouwen is.
        return UserEmailFilter.ORDER + 1;
    }

    private Bucket newBucket() {
        return Bucket.builder()
                .addLimit(
                        limit ->
                                limit.capacity(requestsPerMinute)
                                        .refillIntervally(requestsPerMinute, Duration.ofMinutes(1)))
                .build();
    }

    // Zonder login telt het adres van de verbinding. Nooit X-Forwarded-For: die kiest de afzender.
    private static String clientKey(ServerHttpRequest request) {
        String email = request.getHeaders().getFirst(UserEmailFilter.USER_EMAIL_HEADER);
        return email != null ? email : request.getRemoteAddress().getAddress().getHostAddress();
    }
}
