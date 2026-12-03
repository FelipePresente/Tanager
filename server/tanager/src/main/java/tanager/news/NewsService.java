package tanager.news;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import tanager.news.dto.ArticleRequest;
import tanager.news.dto.ArticleResponse;
import tanager.shared.error.ApiException;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;
import tanager.shared.web.Slugs;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NewsService {

    private static final int WORDS_PER_MINUTE = 220;

    private final ArticleRepository articleRepository;

    public PageResponse<ArticleResponse> published(String category, Pageable pageable) {
        Page<Article> page = StringUtils.hasText(category)
                ? articleRepository.findByStatusAndCategoryIgnoreCase(ArticleStatus.PUBLISHED, category, pageable)
                : articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageable);

        return PageResponse.from(page, ArticleResponse::summary);
    }

    public ArticleResponse bySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .filter(Article::isPublished)
                .orElseThrow(() -> ApiException.notFound("Matéria não encontrada."));

        return ArticleResponse.from(article);
    }

    @Transactional
    public ArticleResponse create(UserPrincipal author, ArticleRequest request) {
        Article article = new Article(uniqueSlug(request.title()), request.title().trim(), request.body(), author.id());

        apply(article, request);

        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional
    public ArticleResponse update(UUID id, ArticleRequest request) {
        Article article = require(id);

        apply(article, request);

        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional
    public void delete(UUID id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Matéria não encontrada."));

        articleRepository.delete(article);
    }

    public PageResponse<ArticleResponse> adminList(ArticleStatus status, Pageable pageable) {
        return PageResponse.from(articleRepository.findByStatus(status, pageable), ArticleResponse::summary);
    }

    public ArticleResponse adminDetail(UUID id) {
        return ArticleResponse.from(require(id));
    }

    private Article require(UUID id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Matéria não encontrada."));
    }

    private void apply(Article article, ArticleRequest request) {
        article.setTitle(request.title().trim());
        article.setExcerpt(request.excerpt().trim());
        article.setBody(request.body());
        article.setCategory(request.category().trim());
        article.setCoverImageUrl(StringUtils.hasText(request.coverImageUrl()) ? request.coverImageUrl().trim() : null);
        article.setReadingMinutes(readingMinutesOf(request.body()));

        boolean publish = Boolean.TRUE.equals(request.publish());

        if (publish && article.getStatus() != ArticleStatus.PUBLISHED) {
            article.setStatus(ArticleStatus.PUBLISHED);
            article.setPublishedAt(Instant.now());
        }
        if (!publish && article.getStatus() == ArticleStatus.PUBLISHED) {
            article.setStatus(ArticleStatus.DRAFT);
            article.setPublishedAt(null);
        }
    }

    private int readingMinutesOf(String body) {
        if (!StringUtils.hasText(body)) {
            return 1;
        }

        int words = body.trim().split("\\s+").length;

        return Math.max(1, (int) Math.ceil((double) words / WORDS_PER_MINUTE));
    }

    private String uniqueSlug(String title) {
        String base = Slugs.uniqueOf(title, null);
        String candidate = base;

        while (articleRepository.existsBySlug(candidate)) {
            candidate = Slugs.uniqueOf(title, UUID.randomUUID().toString().substring(0, 8));
        }

        return candidate;
    }
}
