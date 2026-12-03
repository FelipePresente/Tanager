package tanager.event;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, UUID>, JpaSpecificationExecutor<Event> {

    Optional<Event> findBySlug(String slug);

    List<Event> findByIdInAndStatusOrderByStartsAtAsc(
            Collection<UUID> ids, EventStatus status);

    boolean existsBySlug(String slug);

    @Query(value = "select count(*) from events", nativeQuery = true)
    long countIncludingDeleted();

    @Query(value = "select count(*) from events where slug = :slug", nativeQuery = true)
    long countAnyBySlug(@Param("slug") String slug);

    @Query(value = "select count(*) from events where category_id = :categoryId", nativeQuery = true)
    long countAnyByCategoryId(@Param("categoryId") UUID categoryId);

    List<Event> findByCategoryIdAndStatusAndStartsAtAfterAndIdNot(
            UUID categoryId, EventStatus status, Instant after, UUID excludedId, Pageable pageable);

    @Query("""
            select event.id
              from Event event
              join event.accessibilityTags tag
             where tag.slug in :slugs
             group by event.id
            having count(distinct tag.id) = :total
            """)
    List<UUID> findIdsHavingAllTags(@Param("slugs") Collection<String> slugs, @Param("total") long total);

    @Query("select event.id from Event event where event.createdById = :ownerId and event.status = :status")
    List<UUID> findIdsByOwnerAndStatus(@Param("ownerId") UUID ownerId, @Param("status") EventStatus status);

    @Query("""
            select distinct venue.neighborhood
              from Event event
              join event.venue venue
             where event.status = :status
             order by venue.neighborhood
            """)
    List<String> findDistinctNeighborhoods(@Param("status") EventStatus status);

    long countByCreatedByIdAndStatus(UUID ownerId, EventStatus status);

    long countByCategoryId(UUID categoryId);

    long countByCategoryIdAndStatus(UUID categoryId, EventStatus status);

    @Query("select coalesce(sum(event.confirmedCount), 0) "
            + "from Event event where event.createdById = :ownerId and event.status = :status")
    long sumConfirmedByOwner(@Param("ownerId") UUID ownerId, @Param("status") EventStatus status);

    @Query("select coalesce(sum(event.viewsCount), 0) "
            + "from Event event where event.createdById = :ownerId and event.status = :status")
    long sumViewsByOwner(@Param("ownerId") UUID ownerId, @Param("status") EventStatus status);

    @Modifying
    @Query("update Event event set event.confirmedCount = event.confirmedCount + 1 where event.id = :id")
    void incrementConfirmedCount(@Param("id") UUID id);

    @Modifying
    @Query("update Event event set event.confirmedCount = event.confirmedCount - 1 "
            + "where event.id = :id and event.confirmedCount > 0")
    void decrementConfirmedCount(@Param("id") UUID id);

    @Modifying
    @Query("update Event event set event.viewsCount = event.viewsCount + 1 where event.id = :id")
    void incrementViewsCount(@Param("id") UUID id);
}
