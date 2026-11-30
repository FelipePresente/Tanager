package tanager.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tanager.shared.domain.BaseEntity;

@Entity
@Table(name = "event_partners")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventPartner extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 200)
    private String detail;

    @Column(name = "distance_label", nullable = false, length = 40)
    private String distanceLabel;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public EventPartner(Event event, String name, String category, String detail, String distanceLabel, int sortOrder) {
        this.event = event;
        this.name = name;
        this.category = category;
        this.detail = detail;
        this.distanceLabel = distanceLabel;
        this.sortOrder = sortOrder;
    }
}
