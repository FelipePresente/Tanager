package tanager.user;

import jakarta.validation.constraints.NotNull;

public record ChangeUserStatusRequest(@NotNull(message = "Informe o novo status") UserStatus status) {
}
