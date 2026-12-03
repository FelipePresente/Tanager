package tanager.event.dto;

import java.time.Instant;
import java.util.List;

import tanager.event.EventStatus;
import tanager.event.PriceType;

public record EventSummaryResponse(
        String id,
        String slug,
        String title,
        String categorySlug,
        String categoryName,
        Instant startsAt,
        Instant endsAt,
        String venueName,
        String neighborhood,
        double latitude,
        double longitude,
        PriceType priceType,
        String priceLabel,
        String coverImageUrl,
        List<AccessibilityTagResponse> accessibilityTags,
        EventStatus status,
        String rejectionReason,
        int confirmedCount,
        int viewsCount,
        String createdById) {
}
