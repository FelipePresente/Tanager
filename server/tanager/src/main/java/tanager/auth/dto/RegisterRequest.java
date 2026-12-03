package tanager.auth.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tanager.shared.security.Role;

public record RegisterRequest(
        @NotBlank(message = "Informe o e-mail")
        @Email(message = "E-mail inválido")
        @Size(max = 180, message = "E-mail muito longo")
        String email,

        @NotBlank(message = "Informe o nome")
        @Size(min = 2, max = 80, message = "O nome deve ter entre 2 e 80 caracteres")
        String name,

        @NotBlank(message = "Informe a senha")
        @Size(min = 8, max = 64, message = "A senha deve ter entre 8 e 64 caracteres")
        @Pattern(regexp = "^\\S+$", message = "A senha não pode conter espaços")
        String password,

        @NotNull(message = "Informe sua data de nascimento")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate birthDate,

        Role role) {

    public Role roleOrDefault() {
        return role == null ? Role.CONSUMER : role;
    }
}
