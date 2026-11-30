package tanager.shared.config;

import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RateLimitRuleResolver {

    private final RateLimitProperties properties;
    private final AntPathMatcher matcher = new AntPathMatcher();

    public RateLimitRule resolve(String method, String path) {
        for (RateLimitProperties.Rule candidate : properties.getRules()) {
            if (matches(candidate, method, path)) {
                return new RateLimitRule(
                        candidate.getMethod() + " " + candidate.getPattern(),
                        candidate.getCapacity(),
                        candidate.getRefillSeconds());
            }
        }

        return new RateLimitRule(
                "padrão " + method,
                properties.getDefaultCapacity(),
                properties.getDefaultRefillSeconds());
    }

    private boolean matches(RateLimitProperties.Rule candidate, String method, String path) {
        if (candidate.getPattern() == null || candidate.getPattern().isBlank()) {
            return false;
        }

        if (candidate.getMethod() != null && !candidate.getMethod().equalsIgnoreCase(method)) {
            return false;
        }

        return matcher.match(candidate.getPattern(), path);
    }
}
