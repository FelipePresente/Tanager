package tanager.attendance;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tanager.event.dto.EventSummaryResponse;
import tanager.shared.security.UserPrincipal;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/events/{id}/attendance")
    public ResponseEntity<Void> confirm(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        attendanceService.confirm(id, principal);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/events/{id}/attendance")
    public ResponseEntity<Void> cancel(@PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
        attendanceService.cancel(id, principal);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/attendance")
    public List<String> mine(@AuthenticationPrincipal UserPrincipal principal) {
        return attendanceService.confirmedEventIds(principal);
    }

    @GetMapping("/me/events")
    public List<EventSummaryResponse> confirmedEvents(@AuthenticationPrincipal UserPrincipal principal) {
        return attendanceService.confirmedEvents(principal);
    }
}
