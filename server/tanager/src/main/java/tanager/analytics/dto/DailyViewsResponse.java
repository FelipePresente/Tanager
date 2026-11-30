package tanager.analytics.dto;

import java.time.LocalDate;

public record DailyViewsResponse(LocalDate day, long views) {
}
