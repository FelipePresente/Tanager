package tanager.interaction.dto;

import java.time.Instant;

public record RatingResponse(String userName, int rating, String comment, Instant createdAt) {
}
