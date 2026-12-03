package tanager.shared.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "api.security")
public class SecurityProperties {

    @Valid
    private final Token token = new Token();
    private final Cookie cookie = new Cookie();
    private final Cors cors = new Cors();

    @Getter
    @Setter
    public static class Token {
        @NotBlank(message = "api.security.token.secret precisa ser configurado")
        @Size(min = 32, message = "api.security.token.secret precisa ter pelo menos 32 caracteres")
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
