package tanager.event.dto;

import java.time.Instant;
import java.util.List;

public record MapMarkerResponse(
        String id,
        String slug,
        String title,
        String categorySlug,
        String categoryName,
        double latitude,
        double longitude,
        String venueName,
        String neighborhood,
        Instant startsAt,
        Instant endsAt,
        String priceLabel,
        String coverImageUrl,
        List<AccessibilityTagResponse> accessibilityTags) {
}
