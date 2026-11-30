package tanager.moderation;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "moderation_logs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ModerationLog extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 36)
    private UUID eventId;

    @Column(name = "moderator_id", nullable = false, length = 36)
    private UUID moderatorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModerationAction action;

    @Column(length = 500)
    private String reason;

    public ModerationLog(UUID eventId, UUID moderatorId, ModerationAction action, String reason) {
        this.eventId = eventId;
        this.moderatorId = moderatorId;
        this.action = action;
        this.reason = reason;
    }
}
