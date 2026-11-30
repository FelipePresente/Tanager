package tanager.analytics;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tanager.analytics.dto.EventAnalyticsResponse;
import tanager.analytics.dto.PromoterSummaryResponse;
import tanager.shared.security.UserPrincipal;

@RestController
@RequestMapping("/api/v1/promoter")
@PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public PromoterSummaryResponse summary(@AuthenticationPrincipal UserPrincipal principal) {
        return analyticsService.summary(principal);
    }

    @GetMapping("/events/{id}/analytics")
    public EventAnalyticsResponse event(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {

        return analyticsService.event(id, principal);
    }
}
