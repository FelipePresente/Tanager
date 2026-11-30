package tanager.newsletter;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import tanager.newsletter.dto.SubscribeRequest;
import tanager.shared.error.ApiException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NewsletterService {

    private final NewsletterSubscriberRepository subscriberRepository;

    @Transactional
    public void subscribe(SubscribeRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        NewsletterSubscriber subscriber = subscriberRepository.findByEmail(email)
                .orElseGet(() -> new NewsletterSubscriber(email, newToken(), request.source()));

        subscriber.setStatus(NewsletterStatus.CONFIRMED);
        subscriber.setConfirmedAt(Instant.now());

        if (StringUtils.hasText(request.source())) {
            subscriber.setSource(request.source().trim());
        }

        subscriberRepository.save(subscriber);
    }

    @Transactional
    public void unsubscribe(String token) {
        NewsletterSubscriber subscriber = subscriberRepository.findByToken(token)
                .orElseThrow(() -> ApiException.notFound("Inscrição não encontrada."));

        subscriber.setStatus(NewsletterStatus.UNSUBSCRIBED);
        subscriberRepository.save(subscriber);
    }

    public long activeCount() {
        return subscriberRepository.countByStatus(NewsletterStatus.CONFIRMED);
    }

    private String newToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
