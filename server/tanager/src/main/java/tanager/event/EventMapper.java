package tanager.event;

import java.util.Comparator;
import java.util.List;

import tanager.event.dto.AccessibilityTagResponse;
import tanager.event.dto.EventDetailResponse;
import tanager.event.dto.EventSummaryResponse;
import tanager.event.dto.MapMarkerResponse;
import tanager.event.dto.PartnerResponse;

public final class EventMapper {

    private EventMapper() {
    }

    public static EventSummaryResponse toSummary(Event event) {
        return new EventSummaryResponse(
                event.getId().toString(),
                event.getSlug(),
                event.getTitle(),
                event.getCategory().getSlug(),
                event.getCategory().getName(),
                event.getStartsAt(),
                event.getEndsAt(),
                event.getVenue().getName(),
                event.getVenue().getNeighborhood(),
                event.getVenue().getLatitude(),
                event.getVenue().getLongitude(),
                event.getPriceType(),
                event.getPriceLabel(),
                event.getCoverImageUrl(),
                tagsOf(event),
                event.getStatus(),
                event.getRejectionReason(),
                event.getConfirmedCount(),
                event.getViewsCount(),
                event.getCreatedById() == null ? null : event.getCreatedById().toString());
    }

    public static EventDetailResponse toDetail(Event event) {
        return new EventDetailResponse(
                event.getId().toString(),
                event.getSlug(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory().getSlug(),
                event.getCategory().getName(),
                event.getStartsAt(),
                event.getEndsAt(),
                event.getVenue().getName(),
                event.getVenue().getAddress(),
                event.getVenue().getNeighborhood(),
                event.getVenue().getLatitude(),
                event.getVenue().getLongitude(),
                event.getPriceType(),
                event.getPriceLabel(),
                event.getPriceCents(),
                event.getCoverImageUrl(),
                event.getOrganizerName(),
                tagsOf(event),
                partnersOf(event),
                event.getStatus(),
                event.getRejectionReason(),
                event.getPublishedAt(),
                event.getConfirmedCount(),
                event.getViewsCount(),
                event.getCreatedById() == null ? null : event.getCreatedById().toString(),
                event.getCreatedAt());
    }

    public static MapMarkerResponse toMarker(Event event) {
        return new MapMarkerResponse(
                event.getId().toString(),
                event.getSlug(),
                event.getTitle(),
                event.getCategory().getSlug(),
                event.getCategory().getName(),
                event.getVenue().getLatitude(),
                event.getVenue().getLongitude(),
                event.getVenue().getName(),
                event.getVenue().getNeighborhood(),
                event.getStartsAt(),
                event.getEndsAt(),
                event.getPriceLabel(),
                event.getCoverImageUrl(),
                tagsOf(event));
    }

    private static List<AccessibilityTagResponse> tagsOf(Event event) {
        return event.getAccessibilityTags().stream()
                .sorted(Comparator.comparingInt(AccessibilityTag::getSortOrder))
                .map(AccessibilityTagResponse::from)
                .toList();
    }

    private static List<PartnerResponse> partnersOf(Event event) {
        return event.getPartners().stream()
                .map(PartnerResponse::from)
                .toList();
    }
}
