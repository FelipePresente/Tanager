package tanager.interaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRatingRepository extends JpaRepository<EventRating, UUID> {

    Optional<EventRating> findByEventIdAndUserId(UUID eventId, UUID userId);

    List<EventRating> findByEventIdOrderByCreatedAtDesc(UUID eventId);

    List<EventRating> findByUserIdOrderByCreatedAtDesc(UUID userId);

    long countByEventId(UUID eventId);

    @Query("select coalesce(avg(rating.rating), 0) from EventRating rating where rating.eventId = :eventId")
    double averageRating(@Param("eventId") UUID eventId);
}
