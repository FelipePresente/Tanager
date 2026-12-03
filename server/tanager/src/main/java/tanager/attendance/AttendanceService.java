package tanager.attendance;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.event.EventService;
import tanager.event.dto.EventSummaryResponse;
import tanager.shared.error.ApiException;
import tanager.shared.security.UserPrincipal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EventService eventService;

    @Transactional
    public void confirm(UUID eventId, UserPrincipal principal) {
        eventService.requirePublished(eventId);

        if (attendanceRepository.existsByEventIdAndUserId(eventId, principal.id())) {
            throw ApiException.conflict("Você já confirmou presença neste evento.");
        }

        attendanceRepository.saveAndFlush(new Attendance(eventId, principal.id()));
        eventService.registerConfirmation(eventId);
    }

    @Transactional
    public void cancel(UUID eventId, UserPrincipal principal) {
        if (!attendanceRepository.existsByEventIdAndUserId(eventId, principal.id())) {
            throw ApiException.notFound("Você não confirmou presença neste evento.");
        }

        attendanceRepository.deleteByEventIdAndUserId(eventId, principal.id());
        attendanceRepository.flush();
        eventService.withdrawConfirmation(eventId);
    }

    public List<String> confirmedEventIds(UserPrincipal principal) {
        return attendanceRepository.findByUserIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(attendance -> attendance.getEventId().toString())
                .toList();
    }

    public List<EventSummaryResponse> confirmedEvents(UserPrincipal principal) {
        List<UUID> eventIds = attendanceRepository.findByUserIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(attendance -> attendance.getEventId())
                .toList();

        return eventService.summariesByIds(eventIds);
    }

    public boolean hasAttended(UUID eventId, UUID userId) {
        return attendanceRepository.existsByEventIdAndUserId(eventId, userId);
    }

    public List<UUID> attendeeIds(UUID eventId) {
        return attendanceRepository.findUserIdsByEventId(eventId);
    }

    public List<UUID> attendeeIds(Collection<UUID> eventIds) {
        if (eventIds == null || eventIds.isEmpty()) {
            return List.of();
        }

        return attendanceRepository.findUserIdsByEventIdIn(eventIds);
    }
}
