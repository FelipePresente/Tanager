package tanager.newsletter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubscribeRequest(
        @NotBlank(message = "Informe o e-mail")
        @Email(message = "E-mail inválido")
        @Size(max = 180, message = "E-mail muito longo")
        String email,

        @Size(max = 60, message = "Origem muito longa")
        String source) {
}
