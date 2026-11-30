package tanager.moderation;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tanager.event.EventService;
import tanager.event.dto.EventDetailResponse;
import tanager.moderation.dto.ModerationLogResponse;
import tanager.shared.security.UserPrincipal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModerationService {

    private final EventService eventService;
    private final ModerationLogRepository logRepository;

    @Transactional
    public EventDetailResponse approve(UUID eventId, UserPrincipal moderator) {
        EventDetailResponse approved = eventService.approve(eventId);

        logRepository.save(new ModerationLog(eventId, moderator.id(), ModerationAction.APPROVED, null));

        return approved;
    }

    @Transactional
    public EventDetailResponse reject(UUID eventId, UserPrincipal moderator, String reason) {
        EventDetailResponse rejected = eventService.reject(eventId, reason);

        logRepository.save(new ModerationLog(eventId, moderator.id(), ModerationAction.REJECTED, reason));

        return rejected;
    }

    public List<ModerationLogResponse> history(UUID eventId) {
        return logRepository.findByEventIdOrderByCreatedAtDesc(eventId).stream()
                .map(ModerationLogResponse::from)
                .toList();
    }
}
