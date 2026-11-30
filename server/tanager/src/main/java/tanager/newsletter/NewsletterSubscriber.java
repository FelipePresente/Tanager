package tanager.newsletter;

import java.time.Instant;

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
@Table(name = "newsletter_subscribers")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NewsletterSubscriber extends BaseEntity {

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NewsletterStatus status = NewsletterStatus.CONFIRMED;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(length = 60)
    private String source;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    public NewsletterSubscriber(String email, String token, String source) {
        this.email = email;
        this.token = token;
        this.source = source;
        this.status = NewsletterStatus.CONFIRMED;
        this.confirmedAt = Instant.now();
    }

    public boolean isSubscribed() {
        return status == NewsletterStatus.CONFIRMED;
    }
}
