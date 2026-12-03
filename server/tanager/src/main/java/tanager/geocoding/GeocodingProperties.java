package tanager.geocoding;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.geocoding")
public class GeocodingProperties {

    private String baseUrl = "https://nominatim.openstreetmap.org";

    private String userAgent = "tanager-api/1.0";

    private String language = "pt-BR,pt;q=0.9";

    private int cacheMinutes = 30;
}
