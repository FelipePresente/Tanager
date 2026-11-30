package tanager.analytics.dto;

import java.util.List;

import tanager.event.EventStatus;

public record EventAnalyticsResponse(
        String eventId,
        String title,
        EventStatus status,
        int views,
        int confirmations,
        double conversionRate,
        double averageRating,
        long ratingCount,
        List<SourceShareResponse> sources,
        List<DailyViewsResponse> dailyViews,
        List<AgeBucketResponse> ageBuckets) {
}
