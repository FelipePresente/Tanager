package tanager.interaction;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "event_views",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_view_event_ip_day",
                columnNames = { "event_id", "ip_hash", "viewed_on" }),
        indexes = {
                @Index(name = "idx_view_event_day", columnList = "event_id, viewed_on"),
                @Index(name = "idx_view_day", columnList = "viewed_on") })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventView extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 36)
    private UUID eventId;

    @Column(name = "user_id", length = 36)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ViewSource source;

    @Column(name = "ip_hash", nullable = false, length = 64)
    private String ipHash;

    @Column(name = "viewed_on", nullable = false)
    private LocalDate viewedOn;

    public EventView(
            UUID eventId,
            UUID userId,
            ViewSource source,
            String ipHash,
            LocalDate viewedOn) {

        this.eventId = eventId;
        this.userId = userId;
        this.source = source;
        this.ipHash = ipHash;
        this.viewedOn = viewedOn;
    }
}
