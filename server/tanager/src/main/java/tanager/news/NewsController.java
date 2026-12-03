package tanager.news;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.news.dto.ArticleRequest;
import tanager.news.dto.ArticleResponse;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping("/articles")
    public PageResponse<ArticleResponse> list(
            @RequestParam(required = false) String category,
            @PageableDefault(size = 9, sort = "publishedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return newsService.published(category, pageable);
    }

    @GetMapping("/articles/{slug}")
    public ArticleResponse detail(@PathVariable String slug) {
        return newsService.bySlug(slug);
    }

    @GetMapping("/admin/articles")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<ArticleResponse> adminList(
            @RequestParam(defaultValue = "PUBLISHED") ArticleStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return newsService.adminList(status, pageable);
    }

    @GetMapping("/admin/articles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse adminDetail(@PathVariable UUID id) {
        return newsService.adminDetail(id);
    }

    @PostMapping("/admin/articles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ArticleResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ArticleRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(newsService.create(principal, request));
    }

    @PutMapping("/admin/articles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleResponse update(@PathVariable UUID id, @Valid @RequestBody ArticleRequest request) {
        return newsService.update(id, request);
    }

    @DeleteMapping("/admin/articles/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        newsService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
