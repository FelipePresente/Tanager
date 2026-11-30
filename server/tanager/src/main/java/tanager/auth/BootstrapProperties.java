package tanager.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.bootstrap")
public class BootstrapProperties {

    private String adminEmail;
    private String adminName = "Equipe Tanager";
    private String adminPassword;
}
