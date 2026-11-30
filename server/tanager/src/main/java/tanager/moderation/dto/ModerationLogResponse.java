package tanager.moderation.dto;

import java.time.Instant;
import java.util.UUID;

import tanager.moderation.ModerationAction;
import tanager.moderation.ModerationLog;

public record ModerationLogResponse(UUID id, ModerationAction action, String reason, Instant createdAt) {

    public static ModerationLogResponse from(ModerationLog log) {
        return new ModerationLogResponse(log.getId(), log.getAction(), log.getReason(), log.getCreatedAt());
    }
}
