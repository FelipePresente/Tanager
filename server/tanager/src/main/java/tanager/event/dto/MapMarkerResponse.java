package tanager.event.dto;

import java.time.Instant;

public record MapMarkerResponse(
        String id,
        String slug,
        String title,
        String categorySlug,
        double latitude,
        double longitude,
        Instant startsAt,
        String priceLabel) {
}
