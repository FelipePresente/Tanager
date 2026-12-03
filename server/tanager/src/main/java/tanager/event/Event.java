package tanager.event;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Index;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "events",
        indexes = {
                @Index(name = "idx_event_status_starts", columnList = "status, starts_at"),
                @Index(name = "idx_event_created_by", columnList = "created_by"),
                @Index(name = "idx_event_category", columnList = "category_id"),
                @Index(name = "idx_event_venue", columnList = "venue_id"),
                @Index(name = "idx_event_published_at", columnList = "published_at") })
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Event extends BaseEntity {

    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @Column(nullable = false, length = 120)
    private String title;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_type", nullable = false, length = 20)
    private PriceType priceType = PriceType.FREE;

    @Column(name = "price_cents")
    private Integer priceCents;

    @Column(name = "price_label", nullable = false, length = 60)
    private String priceLabel;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "organizer_name", nullable = false, length = 120)
    private String organizerName;

    @Column(name = "created_by", nullable = false, length = 36)
    private UUID createdById;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.DRAFT;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "confirmed_count", nullable = false)
    private int confirmedCount;

    @Column(name = "views_count", nullable = false)
    private int viewsCount;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @ManyToMany(fetch = FetchType.LAZY)
    @BatchSize(size = 100)
    @JoinTable(
            name = "event_accessibility_tags",
            joinColumns = @JoinColumn(name = "event_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<AccessibilityTag> accessibilityTags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @BatchSize(size = 100)
    @OrderBy("sortOrder ASC")
    private List<EventPartner> partners = new ArrayList<>();

    public Event(String slug, String title, Category category, Venue venue, UUID authorId) {
        this.slug = slug;
        this.title = title;
        this.category = category;
        this.venue = venue;
        this.createdById = authorId;
        this.status = EventStatus.DRAFT;
    }

    public void replacePartners(List<EventPartner> replacements) {
        partners.clear();
        replacements.forEach(partner -> {
            partner.setEvent(this);
            partners.add(partner);
        });
    }

    public void markDeleted() {
        this.deletedAt = Instant.now();
    }

    public boolean isOwnedBy(UUID authorId) {
        return authorId != null && authorId.equals(createdById);
    }

    public boolean isPublished() {
        return status == EventStatus.APPROVED;
    }

}
