package tanager.bootstrap;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.demo-data")
public class DemoDataProperties {

    private boolean enabled;
    private String promoterEmail = "promotor@tanager.local";
    private String promoterName = "Maré Produções";
    private String promoterPassword;
    private String visitorEmail = "visitante@tanager.local";
    private String visitorName = "Ana Costa";
    private String visitorPassword;
}
