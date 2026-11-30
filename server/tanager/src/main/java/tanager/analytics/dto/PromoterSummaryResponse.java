package tanager.analytics.dto;

import java.util.List;

import tanager.event.dto.EventSummaryResponse;

public record PromoterSummaryResponse(
        long publishedEvents,
        long pendingEvents,
        long totalViews,
        long totalConfirmations,
        double conversionRate,
        List<SourceShareResponse> sources,
        List<DailyViewsResponse> dailyViews,
        List<AgeBucketResponse> ageBuckets,
        List<EventSummaryResponse> upcomingEvents) {
}
