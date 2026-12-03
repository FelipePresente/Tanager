package tanager.event.dto;

import java.time.Instant;
import java.util.List;

import tanager.event.PriceType;

public record EventFilter(
        String query,
        List<String> categorySlugs,
        List<String> tagSlugs,
        Instant from,
        Instant to,
        String neighborhood,
        PriceType priceType) {
}
