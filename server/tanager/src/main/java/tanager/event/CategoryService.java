package tanager.event;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.event.dto.CategoryResponse;
import tanager.shared.error.ApiException;
import tanager.shared.web.Slugs;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;

    public List<CategoryResponse> list() {
        return categoryRepository.findAllByOrderBySortOrderAscNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse create(String name, String color, int sortOrder) {
        String trimmed = name.trim();

        if (categoryRepository.findByNameIgnoreCase(trimmed).isPresent()) {
            throw ApiException.conflict("Já existe uma categoria com esse nome.");
        }

        Category category = new Category(uniqueSlug(trimmed), trimmed, color, sortOrder);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(UUID id, String name, String color, int sortOrder) {
        Category category = require(id);

        if (name != null && !name.isBlank()) {
            category.setName(name.trim());
        }
        if (color != null) {
            category.setColor(color);
        }

        category.setSortOrder(sortOrder);

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(UUID id) {
        Category category = require(id);

        if (eventRepository.countAnyByCategoryId(id) > 0) {
            throw ApiException.conflict("Existem eventos usando esta categoria.");
        }

        categoryRepository.delete(category);
    }

    private Category require(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Categoria não encontrada."));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId().toString(),
                category.getSlug(),
                category.getName(),
                category.getColor(),
                eventRepository.countByCategoryIdAndStatus(category.getId(), EventStatus.APPROVED));
    }

    private String uniqueSlug(String name) {
        String base = Slugs.uniqueOf(name, null);
        String candidate = base;

        while (categoryRepository.existsBySlug(candidate)) {
            candidate = Slugs.uniqueOf(name, UUID.randomUUID().toString().substring(0, 6));
        }

        return candidate;
    }
}
