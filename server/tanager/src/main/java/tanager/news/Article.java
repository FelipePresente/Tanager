package tanager.news;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Article extends BaseEntity {

    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 300)
    private String excerpt;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false)
    private String body;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "reading_minutes", nullable = false)
    private int readingMinutes = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArticleStatus status = ArticleStatus.DRAFT;

    @Column(name = "author_id", nullable = false, length = 36)
    private UUID authorId;

    @Column(name = "published_at")
    private Instant publishedAt;

    public Article(String slug, String title, String body, UUID authorId) {
        this.slug = slug;
        this.title = title;
        this.body = body;
        this.authorId = authorId;
        this.status = ArticleStatus.DRAFT;
    }

    public boolean isPublished() {
        return status == ArticleStatus.PUBLISHED;
    }
}
