package tanager.shared.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;
    private int defaultCapacity = 120;
    private int defaultRefillSeconds = 60;
    private List<Rule> rules = new ArrayList<>();

    @Getter
    @Setter
    public static class Rule {

        private String method;
        private String pattern;
        private int capacity;
        private int refillSeconds = 60;
    }
}
