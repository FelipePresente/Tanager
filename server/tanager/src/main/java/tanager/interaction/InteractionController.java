package tanager.interaction;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.interaction.dto.RatingRequest;
import tanager.interaction.dto.RatingSummaryResponse;
import tanager.interaction.dto.ViewRequest;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.ClientIps;

@RestController
@RequestMapping("/api/v1/events/{id}")
@RequiredArgsConstructor
public class InteractionController {

    private final RatingService ratingService;
    private final ViewService viewService;

    @PostMapping("/views")
    public ResponseEntity<Void> trackView(
            @PathVariable UUID id,
            @RequestBody(required = false) ViewRequest request,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {

        viewService.track(id, principal, request == null ? null : request.source(), ClientIps.of(httpRequest));

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ratings")
    public RatingSummaryResponse ratings(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        return ratingService.summary(id, principal);
    }

    @PostMapping("/ratings")
    public RatingSummaryResponse rate(
            @PathVariable UUID id,
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return ratingService.save(id, principal, request.rating(), request.comment());
    }

    @DeleteMapping("/ratings/mine")
    public ResponseEntity<Void> removeRating(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        ratingService.remove(id, principal);

        return ResponseEntity.noContent().build();
    }
}
