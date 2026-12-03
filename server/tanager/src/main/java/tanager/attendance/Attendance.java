package tanager.attendance;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "attendances",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_attendance_event_user",
                columnNames = { "event_id", "user_id" }),
        indexes = @Index(name = "idx_attendance_user_created", columnList = "user_id, created_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance extends BaseEntity {

    @Column(name = "event_id", nullable = false, length = 36)
    private UUID eventId;

    @Column(name = "user_id", nullable = false, length = 36)
    private UUID userId;

    public Attendance(UUID eventId, UUID userId) {
        this.eventId = eventId;
        this.userId = userId;
    }
}
