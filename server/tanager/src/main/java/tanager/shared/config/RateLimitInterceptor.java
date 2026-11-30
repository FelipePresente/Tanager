package tanager.shared.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tanager.shared.web.ClientIps;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_TRACKED_CLIENTS = 100_000;

    private final RateLimitProperties properties;
    private final RateLimitRuleResolver ruleResolver;

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(20))
            .maximumSize(MAX_TRACKED_CLIENTS)
            .build();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {

        if (!properties.isEnabled() || !shouldLimit(request)) {
            return true;
        }

        RateLimitRule rule = ruleResolver.resolve(request.getMethod(), request.getRequestURI());
        String key = rule.key() + "|" + ClientIps.of(request);

        Bucket bucket = buckets.get(key, ignored -> newBucket(rule));

        if (bucket.tryConsume(1)) {
            response.setHeader("X-RateLimit-Limit", String.valueOf(rule.capacity()));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(bucket.getAvailableTokens()));

            return true;
        }

        reject(response, rule);

        return false;
    }

    private boolean shouldLimit(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return false;
        }

        String path = request.getRequestURI();

        return !path.startsWith("/actuator") && !path.startsWith("/media/files");
    }

    private Bucket newBucket(RateLimitRule rule) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(rule.capacity())
                .refillGreedy(rule.capacity(), Duration.ofSeconds(rule.refillSeconds()))
                .build();

        return Bucket.builder().addLimit(limit).build();
    }

    private void reject(HttpServletResponse response, RateLimitRule rule) throws IOException {
        response.setStatus(429);
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(rule.refillSeconds()));
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String body = "{\"type\":\"about:blank\","
                + "\"title\":\"Limite de requisicoes excedido\","
                + "\"status\":429,"
                + "\"detail\":\"Aguarde " + rule.refillSeconds() + " segundos antes de tentar novamente.\"}";

        response.getWriter().write(body);
    }
}
