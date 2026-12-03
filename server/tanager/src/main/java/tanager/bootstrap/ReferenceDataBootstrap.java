package tanager.bootstrap;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.event.AccessibilityTag;
import tanager.event.AccessibilityTagRepository;
import tanager.event.Category;
import tanager.event.CategoryRepository;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class ReferenceDataBootstrap implements ApplicationRunner {

    private final CategoryRepository categoryRepository;
    private final AccessibilityTagRepository tagRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        seedCategories();
        seedAccessibilityTags();
    }

    private void seedCategories() {
        List<Category> existing = categoryRepository.findAll();
        Set<String> slugs = existing.stream()
                .map(category -> category.getSlug().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        Set<String> names = existing.stream()
                .map(category -> category.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        for (SeedCategory seed : CATEGORIES) {
            if (slugs.contains(seed.slug()) || names.contains(seed.name().toLowerCase(Locale.ROOT))) {
                continue;
            }

            categoryRepository.save(new Category(seed.slug(), seed.name(), seed.color(), seed.sortOrder()));
        }
    }

    private void seedAccessibilityTags() {
        Set<String> slugs = tagRepository.findAll().stream()
                .map(tag -> tag.getSlug().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        for (SeedTag seed : TAGS) {
            if (slugs.contains(seed.slug())) {
                continue;
            }

            tagRepository.save(new AccessibilityTag(seed.slug(), seed.label(), seed.icon(), seed.sortOrder()));
        }
    }

    private record SeedCategory(String slug, String name, String color, int sortOrder) {
    }

    private record SeedTag(String slug, String label, String icon, int sortOrder) {
    }

    private static final List<SeedCategory> CATEGORIES = List.of(
            new SeedCategory("musica", "Música", "#c2410c", 0),
            new SeedCategory("cultura", "Cultura", "#7c3aed", 1),
            new SeedCategory("gastronomia", "Gastronomia", "#b45309", 2),
            new SeedCategory("natureza", "Natureza", "#15803d", 3),
            new SeedCategory("esporte", "Esporte", "#0369a1", 4),
            new SeedCategory("familia", "Família", "#be123c", 5));

    private static final List<SeedTag> TAGS = List.of(
            new SeedTag("cadeira-de-rodas", "Acessível para cadeira de rodas", "♿", 0),
            new SeedTag("libras", "Libras", "🤟", 1),
            new SeedTag("audiodescricao", "Audiodescrição", "◉", 2),
            new SeedTag("pet-friendly", "Pet friendly", "🐾", 3),
            new SeedTag("espaco-familia", "Espaço família", "♡", 4));
}
