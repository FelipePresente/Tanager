package tanager.event;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessibilityTagRepository extends JpaRepository<AccessibilityTag, UUID> {

    List<AccessibilityTag> findAllByOrderBySortOrderAsc();

    List<AccessibilityTag> findBySlugIn(Collection<String> slugs);

    Optional<AccessibilityTag> findBySlug(String slug);
}
