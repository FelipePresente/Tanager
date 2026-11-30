package tanager.moderation;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.event.dto.EventDetailResponse;
import tanager.event.dto.RejectEventRequest;
import tanager.moderation.dto.ModerationLogResponse;
import tanager.shared.security.UserPrincipal;

@RestController
@RequestMapping("/api/v1/admin/events/{id}")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ModerationController {

    private final ModerationService moderationService;

    @PostMapping("/approve")
    public EventDetailResponse approve(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal moderator) {
        return moderationService.approve(id, moderator);
    }

    @PostMapping("/reject")
    public EventDetailResponse reject(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal moderator,
            @Valid @RequestBody RejectEventRequest request) {

        return moderationService.reject(id, moderator, request.reason());
    }

    @GetMapping("/moderation")
    public List<ModerationLogResponse> history(@PathVariable UUID id) {
        return moderationService.history(id);
    }
}
