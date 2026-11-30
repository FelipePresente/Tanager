package tanager.event;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tanager.event.dto.EventDetailResponse;
import tanager.event.dto.EventSummaryResponse;
import tanager.event.dto.SaveEventRequest;
import tanager.shared.security.UserPrincipal;
import tanager.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/promoter/events")
@PreAuthorize("hasAnyRole('PROMOTER', 'ADMIN')")
@RequiredArgsConstructor
public class PromoterEventController {

    private final EventService eventService;

    @GetMapping
    public PageResponse<EventSummaryResponse> list(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) EventStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return eventService.mine(principal, status, pageable);
    }

    @PostMapping
    public ResponseEntity<EventDetailResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SaveEventRequest request) {

        EventDetailResponse created = eventService.create(principal, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public EventDetailResponse detail(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        return eventService.detail(id.toString(), principal);
    }

    @PutMapping("/{id}")
    public EventDetailResponse update(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SaveEventRequest request) {

        return eventService.update(id, principal, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        eventService.delete(id, principal);

        return ResponseEntity.noContent().build();
    }
}
