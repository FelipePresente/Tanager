package tanager.shared.time;

import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.time")
public class TimeProperties {

    private ZoneId zone = ZoneId.of("America/Sao_Paulo");
}
