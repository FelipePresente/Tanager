package tanager.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "accessibility_tags")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccessibilityTag extends BaseEntity {

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Column(nullable = false, length = 80)
    private String label;

    @Column(nullable = false, length = 16)
    private String icon;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public AccessibilityTag(String slug, String label, String icon, int sortOrder) {
        this.slug = slug;
        this.label = label;
        this.icon = icon;
        this.sortOrder = sortOrder;
    }
}
