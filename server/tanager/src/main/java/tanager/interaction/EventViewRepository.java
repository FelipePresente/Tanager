package tanager.interaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventViewRepository extends JpaRepository<EventView, UUID> {

    @Modifying
    @Query(value = """
            INSERT IGNORE INTO event_views
                (id, event_id, user_id, source, ip_hash, viewed_on, created_at, updated_at)
            VALUES
                (:id, :eventId, :userId, :source, :ipHash, :viewedOn, :now, :now)
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") String id,
            @Param("eventId") String eventId,
            @Param("userId") String userId,
            @Param("source") String source,
            @Param("ipHash") String ipHash,
            @Param("viewedOn") LocalDate viewedOn,
            @Param("now") LocalDateTime now);

    long countByEventId(UUID eventId);

    @Query("""
            select view.source, count(view)
              from EventView view
             where view.eventId in :eventIds
             group by view.source
            """)
    List<Object[]> countBySourceIn(@Param("eventIds") Collection<UUID> eventIds);

    @Query("""
            select view.viewedOn, count(view)
              from EventView view
             where view.eventId in :eventIds and view.viewedOn >= :since
             group by view.viewedOn
             order by view.viewedOn
            """)
    List<Object[]> countByDaySinceIn(@Param("eventIds") Collection<UUID> eventIds, @Param("since") LocalDate since);
}
