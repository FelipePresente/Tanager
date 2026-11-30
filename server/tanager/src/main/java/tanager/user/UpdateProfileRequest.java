package tanager.user;

import java.time.LocalDate;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(min = 2, max = 80, message = "O nome deve ter entre 2 e 80 caracteres")
        String name,

        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate birthDate,

        @Size(max = 500, message = "A URL do avatar deve ter no máximo 500 caracteres")
        String avatarUrl) {
}
