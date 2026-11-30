package tanager.interaction.dto;

import java.util.List;

public record RatingSummaryResponse(
        double average,
        long count,
        Integer myRating,
        List<RatingResponse> reviews) {
}
