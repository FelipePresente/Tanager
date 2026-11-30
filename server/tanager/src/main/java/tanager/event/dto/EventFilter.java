package tanager.event.dto;

import java.time.Instant;
import java.util.List;

import tanager.event.PriceType;

public record EventFilter(
        String query,
        String categorySlug,
        List<String> tagSlugs,
        Instant from,
        Instant to,
        String neighborhood,
        PriceType priceType) {
}
