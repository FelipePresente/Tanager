package tanager.shared.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "api.storage")
public class StorageProperties {

    private String location = "./uploads";

    private String publicUrl = "http://localhost:8080/media/files";
}
