package tanager.event;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tanager.event.dto.AccessibilityTagResponse;

@RestController
@RequestMapping("/api/v1/accessibility-tags")
@RequiredArgsConstructor
public class AccessibilityTagController {

    private final AccessibilityTagRepository tagRepository;

    @GetMapping
    public List<AccessibilityTagResponse> list() {
        return tagRepository.findAllByOrderBySortOrderAsc().stream()
                .map(AccessibilityTagResponse::from)
                .toList();
    }
}
