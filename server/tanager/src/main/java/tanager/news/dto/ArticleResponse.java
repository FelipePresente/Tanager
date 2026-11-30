package tanager.news.dto;

import java.time.Instant;

import tanager.news.Article;
import tanager.news.ArticleStatus;

public record ArticleResponse(
        String id,
        String slug,
        String title,
        String excerpt,
        String body,
        String category,
        String coverImageUrl,
        int readingMinutes,
        ArticleStatus status,
        Instant publishedAt,
        Instant createdAt) {

    public static ArticleResponse from(Article article) {
        return new ArticleResponse(
                article.getId().toString(),
                article.getSlug(),
                article.getTitle(),
                article.getExcerpt(),
                article.getBody(),
                article.getCategory(),
                article.getCoverImageUrl(),
                article.getReadingMinutes(),
                article.getStatus(),
                article.getPublishedAt(),
                article.getCreatedAt());
    }

    public static ArticleResponse summary(Article article) {
        return new ArticleResponse(
                article.getId().toString(),
                article.getSlug(),
                article.getTitle(),
                article.getExcerpt(),
                null,
                article.getCategory(),
                article.getCoverImageUrl(),
                article.getReadingMinutes(),
                article.getStatus(),
                article.getPublishedAt(),
                article.getCreatedAt());
    }
}
