package tanager.interaction;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "event_ratings",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_rating_event_user",
                columnNames = { "event_id", "user_id" }),
        indexes = @Index(name = "idx_rating_event_created", columnList = "event_id, created_at"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventRating extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 36)
    private UUID eventId;

    @Column(name = "user_id", nullable = false, length = 36)
    private UUID userId;

    @Column(nullable = false)
    private int rating;

    @Column(length = 500)
    private String comment;

    public EventRating(UUID eventId, UUID userId, int rating, String comment) {
        this.eventId = eventId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }
}
