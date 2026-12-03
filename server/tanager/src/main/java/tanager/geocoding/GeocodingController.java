package tanager.geocoding;

import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/geocoding")
public class GeocodingController {

    private final ReverseGeocodeService service;

    public GeocodingController(ReverseGeocodeService service) {
        this.service = service;
    }

    @GetMapping("/reverse")
    public ResponseEntity<ReverseGeocodeResponse> reverse(
            @RequestParam double latitude,
            @RequestParam double longitude) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)).cachePrivate())
                .body(service.reverse(latitude, longitude));
    }
}
