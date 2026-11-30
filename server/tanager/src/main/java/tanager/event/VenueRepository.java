package tanager.event;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, UUID> {

    Optional<Venue> findFirstByNameIgnoreCaseAndNeighborhoodIgnoreCase(String name, String neighborhood);
}
