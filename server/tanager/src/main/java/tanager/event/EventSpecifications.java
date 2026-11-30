package tanager.event;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import tanager.event.dto.EventFilter;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> from(EventFilter filter) {
        List<Specification<Event>> parts = new ArrayList<>();

        if (filter == null) {
            return null;
        }
        if (StringUtils.hasText(filter.query())) {
            parts.add(matchesText(filter.query()));
        }
        if (StringUtils.hasText(filter.categorySlug())) {
            parts.add(hasCategory(filter.categorySlug()));
        }
        if (StringUtils.hasText(filter.neighborhood())) {
            parts.add(inNeighborhood(filter.neighborhood()));
        }
        if (filter.priceType() != null) {
            parts.add(hasPriceType(filter.priceType()));
        }
        if (filter.from() != null) {
            parts.add(startsOnOrAfter(filter.from()));
        }
        if (filter.to() != null) {
            parts.add(startsBefore(filter.to()));
        }

        return parts.stream().reduce(Specification::and).orElse(null);
    }

    public static Specification<Event> hasStatus(EventStatus status) {
        return (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<Event> ownedBy(UUID ownerId) {
        return (root, query, builder) -> builder.equal(root.get("createdById"), ownerId);
    }

    public static Specification<Event> withIdIn(Collection<UUID> ids) {
        return (root, query, builder) -> root.get("id").in(ids);
    }

    public static Specification<Event> startsOnOrAfter(Instant moment) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("startsAt"), moment);
    }

    public static Specification<Event> startsBefore(Instant moment) {
        return (root, query, builder) -> builder.lessThanOrEqualTo(root.get("startsAt"), moment);
    }

    private static Specification<Event> hasCategory(String slug) {
        return (root, query, builder) -> builder.equal(root.get("category").get("slug"), slug);
    }

    private static Specification<Event> hasPriceType(PriceType priceType) {
        return (root, query, builder) -> builder.equal(root.get("priceType"), priceType);
    }

    private static Specification<Event> inNeighborhood(String neighborhood) {
        return (root, query, builder) -> {
            Join<Event, Venue> venue = root.join("venue", JoinType.INNER);

            return builder.equal(builder.lower(venue.get("neighborhood")), neighborhood.toLowerCase(Locale.ROOT));
        };
    }

    private static Specification<Event> matchesText(String term) {
        String pattern = "%" + term.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, builder) -> {
            Join<Event, Venue> venue = root.join("venue", JoinType.INNER);

            return builder.or(
                    builder.like(builder.lower(root.get("title")), pattern),
                    builder.like(builder.lower(root.get("description")), pattern),
                    builder.like(builder.lower(venue.get("name")), pattern),
                    builder.like(builder.lower(venue.get("neighborhood")), pattern));
        };
    }
}
