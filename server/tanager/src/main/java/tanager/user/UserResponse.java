package tanager.user;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import tanager.shared.security.Role;

public record UserResponse(
        UUID id,
        String email,
        String name,
        Role role,
        UserStatus status,
        LocalDate birthDate,
        String avatarUrl,
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getStatus(),
                user.getBirthDate(),
                user.getAvatarUrl(),
                user.getCreatedAt());
    }
}
