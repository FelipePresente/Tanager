package tanager.interaction.dto;

import java.time.Instant;

public record MyRatingResponse(
        String eventId,
        int rating,
        String comment,
        Instant createdAt) {
}
