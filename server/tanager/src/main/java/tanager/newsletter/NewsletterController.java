package tanager.newsletter;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.newsletter.dto.SubscribeRequest;

@RestController
@RequestMapping("/api/v1/newsletter")
@RequiredArgsConstructor
public class NewsletterController {

    private final NewsletterService newsletterService;

    @PostMapping
    public ResponseEntity<Void> subscribe(@Valid @RequestBody SubscribeRequest request) {
        newsletterService.subscribe(request);

        return ResponseEntity.accepted().build();
    }

    @GetMapping("/unsubscribe")
    public ResponseEntity<Void> unsubscribe(@RequestParam String token) {
        newsletterService.unsubscribe(token);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/total")
    @PreAuthorize("hasRole('ADMIN')")
    public long total() {
        return newsletterService.activeCount();
    }
}
