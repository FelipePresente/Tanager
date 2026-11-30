package tanager.attendance;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "attendances")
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
