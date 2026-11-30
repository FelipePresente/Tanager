package tanager.attendance;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    boolean existsByEventIdAndUserId(UUID eventId, UUID userId);

    List<Attendance> findByUserIdOrderByCreatedAtDesc(UUID userId);

    void deleteByEventIdAndUserId(UUID eventId, UUID userId);

    @Query("select attendance.userId from Attendance attendance where attendance.eventId = :eventId")
    List<UUID> findUserIdsByEventId(@Param("eventId") UUID eventId);

    @Query("select distinct attendance.userId from Attendance attendance where attendance.eventId in :eventIds")
    List<UUID> findUserIdsByEventIdIn(@Param("eventIds") Collection<UUID> eventIds);
}
