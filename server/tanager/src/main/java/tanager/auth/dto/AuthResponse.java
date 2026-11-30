package tanager.auth.dto;

import tanager.user.UserResponse;

public record AuthResponse(UserResponse user) {
}
