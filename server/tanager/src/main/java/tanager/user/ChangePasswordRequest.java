package tanager.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Informe a senha atual")
        String currentPassword,

        @NotBlank(message = "Informe a nova senha")
        @Size(min = 8, max = 64, message = "A nova senha deve ter entre 8 e 64 caracteres")
        @Pattern(regexp = "^\\S+$", message = "A nova senha não pode conter espaços")
        String newPassword) {
}
