package tanager.event;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import tanager.event.dto.EventDetailResponse;
import tanager.event.dto.EventFilter;
import tanager.event.dto.EventSummaryResponse;
import tanager.event.dto.MapMarkerResponse;
import tanager.event.dto.PartnerRequest;
import tanager.event.dto.SaveEventRequest;
import tanager.event.dto.VenueRequest;
import tanager.shared.error.ApiException;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;
import tanager.shared.web.Slugs;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private static final int MAX_MARKERS = 500;
    private static final int RELATED_LIMIT = 3;
    private static final Duration ONGOING_WINDOW = Duration.ofHours(12);

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final AccessibilityTagRepository tagRepository;
    private final VenueRepository venueRepository;

    public PageResponse<EventSummaryResponse> search(EventFilter filter, Pageable pageable) {
        Specification<Event> specification = combine(
                EventSpecifications.from(filter),
                EventSpecifications.hasStatus(EventStatus.APPROVED),
                tagSpecification(filter == null ? null : filter.tagSlugs()));

        Page<Event> page = specification == null
                ? eventRepository.findAll(pageable)
                : eventRepository.findAll(specification, pageable);

        return PageResponse.from(page, EventMapper::toSummary);
    }

    public List<EventSummaryResponse> summariesByIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return eventRepository.findByIdInAndStatusOrderByStartsAtAsc(ids, EventStatus.APPROVED)
                .stream()
                .map(EventMapper::toSummary)
                .toList();
    }

    public List<MapMarkerResponse> markers(EventFilter filter) {
        Instant from = filter != null && filter.from() != null
                ? filter.from()
                : Instant.now().minus(ONGOING_WINDOW);

        Specification<Event> specification = combine(
                EventSpecifications.from(filter),
                EventSpecifications.hasStatus(EventStatus.APPROVED),
                EventSpecifications.startsOnOrAfter(from),
                tagSpecification(filter == null ? null : filter.tagSlugs()));

        List<Event> events = eventRepository.findAll(
                specification,
                PageRequest.of(0, MAX_MARKERS, Sort.by(Sort.Direction.ASC, "startsAt"))).getContent();

        return events.stream().map(EventMapper::toMarker).toList();
    }

    public EventDetailResponse detail(String key, UserPrincipal viewer) {
        Event event = resolve(key);

        if (!event.isPublished() && !canManage(event, viewer)) {
            throw ApiException.notFound("Evento não encontrado.");
        }

        return EventMapper.toDetail(event);
    }

    public List<EventSummaryResponse> related(String key) {
        Event event = resolve(key);

        List<Event> related = eventRepository.findByCategoryIdAndStatusAndStartsAtAfterAndIdNot(
                event.getCategory().getId(),
                EventStatus.APPROVED,
                Instant.now(),
                event.getId(),
                PageRequest.of(0, RELATED_LIMIT, Sort.by(Sort.Direction.ASC, "startsAt")));

        return related.stream().map(EventMapper::toSummary).toList();
    }

    public List<String> neighborhoods() {
        return eventRepository.findDistinctNeighborhoods(EventStatus.APPROVED);
    }

    @Transactional
    public EventDetailResponse create(UserPrincipal author, SaveEventRequest request) {
        validatePeriod(request);
        validateVenue(request.venue());

        Category category = requireCategory(request.categorySlug());
        Venue venue = resolveVenue(request.venue());

        Event event = new Event(uniqueSlug(request.title()), request.title().trim(), category, venue, author.id());

        apply(event, request, category, venue);
        event.setStatus(EventStatus.PENDING);

        return EventMapper.toDetail(eventRepository.save(event));
    }

    @Transactional
    public EventDetailResponse update(UUID id, UserPrincipal actor, SaveEventRequest request) {
        Event event = requireManageable(id, actor);

        validatePeriod(request);
        validateVenue(request.venue());

        Category category = requireCategory(request.categorySlug());
        Venue venue = resolveVenue(request.venue());

        apply(event, request, category, venue);

        if (event.getStatus() == EventStatus.APPROVED || event.getStatus() == EventStatus.REJECTED) {
            event.setStatus(EventStatus.PENDING);
            event.setPublishedAt(null);
            event.setRejectionReason(null);
        }

        return EventMapper.toDetail(eventRepository.save(event));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal actor) {
        Event event = requireManageable(id, actor);

        event.markDeleted();
        eventRepository.save(event);
    }

    public PageResponse<EventSummaryResponse> mine(UserPrincipal owner, EventStatus status, Pageable pageable) {
        Specification<Event> specification = combine(
                EventSpecifications.ownedBy(owner.id()),
                status == null ? null : EventSpecifications.hasStatus(status));

        Page<Event> page = eventRepository.findAll(specification, pageable);

        return PageResponse.from(page, EventMapper::toSummary);
    }

    public PageResponse<EventDetailResponse> byStatus(EventStatus status, Pageable pageable) {
        Page<Event> page = eventRepository.findAll(EventSpecifications.hasStatus(status), pageable);

        return PageResponse.from(page, EventMapper::toDetail);
    }

    @Transactional
    public EventDetailResponse approve(UUID id) {
        Event event = require(id);

        if (event.getStatus() != EventStatus.PENDING) {
            throw ApiException.conflict("Apenas eventos em análise podem ser aprovados.");
        }

        event.setStatus(EventStatus.APPROVED);
        event.setPublishedAt(Instant.now());
        event.setRejectionReason(null);

        return EventMapper.toDetail(eventRepository.save(event));
    }

    @Transactional
    public EventDetailResponse reject(UUID id, String reason) {
        Event event = require(id);

        if (event.getStatus() != EventStatus.PENDING) {
            throw ApiException.conflict("Apenas eventos em análise podem ser recusados.");
        }

        event.setStatus(EventStatus.REJECTED);
        event.setPublishedAt(null);
        event.setRejectionReason(reason);

        return EventMapper.toDetail(eventRepository.save(event));
    }

    @Transactional
    public void registerConfirmation(UUID eventId) {
        eventRepository.incrementConfirmedCount(eventId);
    }

    @Transactional
    public void withdrawConfirmation(UUID eventId) {
        eventRepository.decrementConfirmedCount(eventId);
    }

    @Transactional
    public void registerView(UUID eventId) {
        eventRepository.incrementViewsCount(eventId);
    }

    public OwnerTotals ownerTotals(UUID ownerId) {
        return new OwnerTotals(
                eventRepository.countByCreatedByIdAndStatus(ownerId, EventStatus.APPROVED),
                eventRepository.countByCreatedByIdAndStatus(ownerId, EventStatus.PENDING),
                eventRepository.sumViewsByOwner(ownerId, EventStatus.APPROVED),
                eventRepository.sumConfirmedByOwner(ownerId, EventStatus.APPROVED));
    }

    public List<UUID> ownedEventIds(UUID ownerId) {
        return eventRepository.findIdsByOwnerAndStatus(ownerId, EventStatus.APPROVED);
    }

    public List<EventSummaryResponse> upcomingOwned(UUID ownerId, int limit) {
        Specification<Event> specification = combine(
                EventSpecifications.ownedBy(ownerId),
                EventSpecifications.hasStatus(EventStatus.APPROVED),
                EventSpecifications.startsOnOrAfter(Instant.now()));

        return eventRepository
                .findAll(specification, PageRequest.of(0, limit, Sort.by(Sort.Direction.ASC, "startsAt")))
                .getContent()
                .stream()
                .map(EventMapper::toSummary)
                .toList();
    }

    public EventDetailResponse ownedDetail(UUID id, UserPrincipal actor) {
        return EventMapper.toDetail(requireManageable(id, actor));
    }

    public Event requirePublished(UUID id) {
        Event event = require(id);

        if (!event.isPublished()) {
            throw ApiException.notFound("Evento não encontrado.");
        }

        return event;
    }

    public record OwnerTotals(long published, long pending, long views, long confirmations) {
    }

    private Event require(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Evento não encontrado."));
    }

    private Event requireManageable(UUID id, UserPrincipal actor) {
        Event event = require(id);

        if (!canManage(event, actor)) {
            throw ApiException.forbidden("Você não pode alterar este evento.");
        }

        return event;
    }

    private boolean canManage(Event event, UserPrincipal actor) {
        return actor != null
                && (actor.isAdmin() || actor.id().equals(event.getCreatedById()));
    }

    private Event resolve(String key) {
        if (key == null || key.isBlank()) {
            throw ApiException.badRequest("Informe o evento.");
        }

        Optional<UUID> id = parseUuid(key);

        if (id.isPresent()) {
            return eventRepository.findById(id.get())
                    .orElseGet(() -> eventRepository.findBySlug(key)
                            .orElseThrow(() -> ApiException.notFound("Evento não encontrado.")));
        }

        return eventRepository.findBySlug(key)
                .orElseThrow(() -> ApiException.notFound("Evento não encontrado."));
    }

    private Optional<UUID> parseUuid(String value) {
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private void apply(Event event, SaveEventRequest request, Category category, Venue venue) {
        event.setTitle(request.title().trim());
        event.setDescription(request.description().trim());
        event.setCategory(category);
        event.setVenue(venue);
        event.setStartsAt(request.startsAt());
        event.setEndsAt(request.endsAt());
        event.setPriceType(request.priceType());
        event.setPriceCents(request.priceType() == PriceType.PAID ? request.priceCents() : null);
        event.setPriceLabel(request.priceLabel().trim());
        event.setCoverImageUrl(StringUtils.hasText(request.coverImageUrl()) ? request.coverImageUrl().trim() : null);
        event.setOrganizerName(request.organizerName().trim());
        event.setAccessibilityTags(resolveTags(request.accessibilityTagSlugs()));
        event.replacePartners(resolvePartners(request.partners()));
    }

    private void validatePeriod(SaveEventRequest request) {
        if (request.startsAt() == null || request.endsAt() == null) {
            throw ApiException.badRequest("Informe o início e o término do evento.");
        }
        if (!request.startsAt().isAfter(Instant.now())) {
            throw ApiException.badRequest("O início do evento deve ser no futuro.");
        }
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw ApiException.badRequest("O término deve ser posterior ao início.");
        }
        if (request.priceType() == PriceType.PAID
                && (request.priceCents() == null || request.priceCents() <= 0)) {
            throw ApiException.badRequest("Informe o valor do ingresso para eventos pagos.");
        }
    }

    private void validateVenue(VenueRequest venue) {
        if (venue == null
                || venue.latitude() == null
                || !Double.isFinite(venue.latitude())
                || venue.latitude() < -90
                || venue.latitude() > 90) {
            throw ApiException.badRequest("Informe uma latitude válida.");
        }
        if (venue.longitude() == null
                || !Double.isFinite(venue.longitude())
                || venue.longitude() < -180
                || venue.longitude() > 180) {
            throw ApiException.badRequest("Informe uma longitude válida.");
        }
    }

    private Category requireCategory(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> ApiException.badRequest("Categoria inexistente."));
    }

    private Venue resolveVenue(VenueRequest request) {
        String name = request.name().trim();
        String neighborhood = request.neighborhood().trim();

        Venue venue = venueRepository
                .findFirstByNameIgnoreCaseAndNeighborhoodIgnoreCase(name, neighborhood)
                .orElseGet(() -> new Venue(name, request.address().trim(), neighborhood, request.latitude(), request.longitude()));

        venue.relocate(request.address().trim(), neighborhood, request.latitude(), request.longitude());

        return venueRepository.save(venue);
    }

    private Set<AccessibilityTag> resolveTags(List<String> slugs) {
        if (slugs == null || slugs.isEmpty()) {
            return new LinkedHashSet<>();
        }

        Set<String> requested = new LinkedHashSet<>(slugs.stream()
                .filter(StringUtils::hasText)
                .map(slug -> slug.trim().toLowerCase(Locale.ROOT))
                .toList());

        if (requested.isEmpty()) {
            return new LinkedHashSet<>();
        }

        List<AccessibilityTag> found = tagRepository.findBySlugIn(requested);

        if (found.size() != requested.size()) {
            throw ApiException.badRequest("Um ou mais recursos de acessibilidade são inválidos.");
        }

        return new LinkedHashSet<>(found);
    }

    private List<EventPartner> resolvePartners(List<PartnerRequest> partners) {
        if (partners == null || partners.isEmpty()) {
            return new ArrayList<>();
        }

        List<EventPartner> resolved = new ArrayList<>();

        for (int index = 0; index < partners.size(); index++) {
            PartnerRequest partner = partners.get(index);

            if (!StringUtils.hasText(partner.name())) {
                continue;
            }

            resolved.add(new EventPartner(
                    null,
                    partner.name().trim(),
                    StringUtils.hasText(partner.category()) ? partner.category().trim() : "",
                    StringUtils.hasText(partner.detail()) ? partner.detail().trim() : "",
                    StringUtils.hasText(partner.distance()) ? partner.distance().trim() : "",
                    index));
        }

        return resolved;
    }

    private String uniqueSlug(String title) {
        String base = Slugs.uniqueOf(title, null);
        String candidate = base;

        while (eventRepository.countAnyBySlug(candidate) > 0) {
            candidate = Slugs.uniqueOf(title, UUID.randomUUID().toString().substring(0, 8));
        }

        return candidate;
    }

    @SafeVarargs
    private final Specification<Event> combine(Specification<Event>... parts) {
        Specification<Event> result = null;

        for (Specification<Event> part : parts) {
            if (part == null) {
                continue;
            }
            result = result == null ? part : result.and(part);
        }

        return result;
    }

    private Specification<Event> tagSpecification(List<String> slugs) {
        if (slugs == null || slugs.isEmpty()) {
            return null;
        }

        List<String> filtered = slugs.stream()
                .filter(StringUtils::hasText)
                .map(slug -> slug.trim().toLowerCase(Locale.ROOT))
                .toList();

        if (filtered.isEmpty()) {
            return null;
        }

        List<UUID> ids = eventRepository.findIdsHavingAllTags(filtered, filtered.size());

        if (ids.isEmpty()) {
            return (root, query, builder) -> builder.disjunction();
        }

        return EventSpecifications.withIdIn(ids);
    }
}
