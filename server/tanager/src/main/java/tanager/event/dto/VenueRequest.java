package tanager.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VenueRequest(
        @NotBlank(message = "Informe o nome do local")
        @Size(max = 120, message = "Nome do local muito longo")
        String name,

        @NotBlank(message = "Informe o endereço")
        @Size(max = 200, message = "Endereço muito longo")
        String address,

        @NotBlank(message = "Informe o bairro")
        @Size(max = 80, message = "Bairro muito longo")
        String neighborhood,

        @NotNull(message = "Informe a latitude")
        Double latitude,

        @NotNull(message = "Informe a longitude")
        Double longitude) {
}
