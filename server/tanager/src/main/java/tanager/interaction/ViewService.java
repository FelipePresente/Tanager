package tanager.interaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.event.EventService;
import tanager.shared.security.UserPrincipal;
import tanager.shared.time.TimeProperties;
import tanager.shared.web.ClientIps;

@Service
@RequiredArgsConstructor
public class ViewService {

    private final EventViewRepository viewRepository;
    private final EventService eventService;
    private final TimeProperties timeProperties;

    public Map<ViewSource, Long> sourceBreakdown(UUID eventId) {
        return sourceBreakdown(List.of(eventId));
    }

    public Map<LocalDate, Long> dailyViews(UUID eventId, int days) {
        return dailyViews(List.of(eventId), days);
    }

    private Map<ViewSource, Long> emptyBreakdown() {
        Map<ViewSource, Long> breakdown = new LinkedHashMap<>();

        for (ViewSource source : ViewSource.values()) {
            breakdown.put(source, 0L);
        }

        return breakdown;
    }

    private Map<LocalDate, Long> emptyDays(int days) {
        int window = Math.max(days, 1);
        LocalDate since = LocalDate.now(timeProperties.getZone()).minusDays(window - 1L);
        Map<LocalDate, Long> counts = new LinkedHashMap<>();

        for (int index = 0; index < window; index++) {
            counts.put(since.plusDays(index), 0L);
        }

        return counts;
    }

    public Map<ViewSource, Long> sourceBreakdown(Collection<UUID> eventIds) {
        Map<ViewSource, Long> breakdown = emptyBreakdown();

        if (eventIds == null || eventIds.isEmpty()) {
            return breakdown;
        }

        for (Object[] row : viewRepository.countBySourceIn(eventIds)) {
            breakdown.put((ViewSource) row[0], ((Number) row[1]).longValue());
        }

        return breakdown;
    }

    public Map<LocalDate, Long> dailyViews(Collection<UUID> eventIds, int days) {
        Map<LocalDate, Long> counts = emptyDays(days);

        if (eventIds == null || eventIds.isEmpty()) {
            return counts;
        }

        LocalDate since = LocalDate.now(timeProperties.getZone()).minusDays(Math.max(days, 1) - 1L);

        for (Object[] row : viewRepository.countByDaySinceIn(eventIds, since)) {
            counts.put((LocalDate) row[0], ((Number) row[1]).longValue());
        }

        return counts;
    }

    @Transactional
    public void track(UUID eventId, UserPrincipal principal, ViewSource source, String clientIp) {
        eventService.requirePublished(eventId);

        LocalDate today = LocalDate.now(timeProperties.getZone());

        int inserted = viewRepository.insertIfAbsent(
                UUID.randomUUID().toString(),
                eventId.toString(),
                principal == null ? null : principal.id().toString(),
                (source == null ? ViewSource.DIRECT : source).name(),
                ClientIps.hash(clientIp),
                today,
                LocalDateTime.now(ZoneOffset.UTC));

        if (inserted > 0) {
            eventService.registerView(eventId);
        }
    }
}
