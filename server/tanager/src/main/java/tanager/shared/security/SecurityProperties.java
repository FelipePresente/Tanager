package tanager.shared.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.security")
public class SecurityProperties {

    private final Token token = new Token();
    private final Cookie cookie = new Cookie();
    private final Cors cors = new Cors();

    @Getter
    @Setter
    public static class Token {
        private String secret;
        private String issuer = "tanager-api";
        private long expirationMinutes = 10_080;
    }

    @Getter
    @Setter
    public static class Cookie {
        private String name = "access_token";
        private boolean secure;
        private String sameSite = "Lax";
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> origins = List.of();
    }
}
