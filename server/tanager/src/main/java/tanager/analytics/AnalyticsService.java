package tanager.analytics;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.analytics.dto.AgeBucketResponse;
import tanager.analytics.dto.DailyViewsResponse;
import tanager.analytics.dto.EventAnalyticsResponse;
import tanager.analytics.dto.PromoterSummaryResponse;
import tanager.analytics.dto.SourceShareResponse;
import tanager.attendance.AttendanceService;
import tanager.event.EventService;
import tanager.event.dto.EventDetailResponse;
import tanager.interaction.RatingService;
import tanager.interaction.ViewService;
import tanager.interaction.ViewSource;
import tanager.shared.security.UserPrincipal;
import tanager.shared.time.TimeProperties;
import tanager.user.UserDirectory;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final int WINDOW_DAYS = 14;
    private static final int UPCOMING_LIMIT = 5;
    private static final String UNKNOWN = "Não informado";

    private final EventService eventService;
    private final ViewService viewService;
    private final RatingService ratingService;
    private final AttendanceService attendanceService;
    private final UserDirectory userDirectory;
    private final TimeProperties timeProperties;

    public PromoterSummaryResponse summary(UserPrincipal owner) {
        EventService.OwnerTotals totals = eventService.ownerTotals(owner.id());
        List<UUID> eventIds = eventService.ownedEventIds(owner.id());

        return new PromoterSummaryResponse(
                totals.published(),
                totals.pending(),
                totals.views(),
                totals.confirmations(),
                percentage(totals.confirmations(), totals.views()),
                shares(viewService.sourceBreakdown(eventIds)),
                days(viewService.dailyViews(eventIds, WINDOW_DAYS)),
                ageBuckets(attendanceService.attendeeIds(eventIds)),
                eventService.upcomingOwned(owner.id(), UPCOMING_LIMIT));
    }

    public EventAnalyticsResponse event(UUID eventId, UserPrincipal owner) {
        EventDetailResponse detail = eventService.ownedDetail(eventId, owner);

        return new EventAnalyticsResponse(
                eventId.toString(),
                detail.title(),
                detail.status(),
                detail.viewsCount(),
                detail.confirmedCount(),
                percentage(detail.confirmedCount(), detail.viewsCount()),
                ratingService.averageRating(eventId),
                ratingService.ratingCount(eventId),
                shares(viewService.sourceBreakdown(eventId)),
                days(viewService.dailyViews(eventId, WINDOW_DAYS)),
                ageBuckets(attendanceService.attendeeIds(eventId)));
    }

    private List<SourceShareResponse> shares(Map<ViewSource, Long> breakdown) {
        long total = breakdown.values().stream().mapToLong(Long::longValue).sum();

        return breakdown.entrySet().stream()
                .map(entry -> new SourceShareResponse(entry.getKey(), entry.getValue(), percentage(entry.getValue(), total)))
                .toList();
    }

    private List<DailyViewsResponse> days(Map<LocalDate, Long> counts) {
        return counts.entrySet().stream()
                .map(entry -> new DailyViewsResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<AgeBucketResponse> ageBuckets(List<UUID> attendeeIds) {
        String[] labels = {"Até 17", "18 a 24", "25 a 34", "35 a 44", "45 a 54", "55 ou mais", UNKNOWN};
        long[] counts = new long[labels.length];

        Map<UUID, LocalDate> birthDates = userDirectory.birthDatesOf(attendeeIds);

        for (UUID attendeeId : attendeeIds) {
            LocalDate birthDate = birthDates.get(attendeeId);

            if (birthDate == null) {
                counts[labels.length - 1]++;
                continue;
            }

            counts[bucketOf(Period.between(birthDate, LocalDate.now(timeProperties.getZone())).getYears())]++;
        }

        List<AgeBucketResponse> buckets = new ArrayList<>();

        for (int index = 0; index < labels.length; index++) {
            buckets.add(new AgeBucketResponse(labels[index], counts[index], percentage(counts[index], attendeeIds.size())));
        }

        return buckets;
    }

    private int bucketOf(int age) {
        if (age < 18) {
            return 0;
        }
        if (age < 25) {
            return 1;
        }
        if (age < 35) {
            return 2;
        }
        if (age < 45) {
            return 3;
        }
        if (age < 55) {
            return 4;
        }

        return 5;
    }

    private double percentage(long part, long total) {
        if (total <= 0) {
            return 0;
        }

        return Math.round((part * 10000.0) / total) / 100.0;
    }
}
