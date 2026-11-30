package tanager.event.dto;

import java.time.Instant;
import java.util.List;

import tanager.event.EventStatus;
import tanager.event.PriceType;

public record EventDetailResponse(
        String id,
        String slug,
        String title,
        String description,
        String categorySlug,
        String categoryName,
        Instant startsAt,
        Instant endsAt,
        String venueName,
        String address,
        String neighborhood,
        double latitude,
        double longitude,
        PriceType priceType,
        String priceLabel,
        Integer priceCents,
        String coverImageUrl,
        String organizerName,
        List<AccessibilityTagResponse> accessibilityTags,
        List<PartnerResponse> partners,
        EventStatus status,
        String rejectionReason,
        Instant publishedAt,
        int confirmedCount,
        int viewsCount,
        String createdById,
        Instant createdAt) {
}
