package tanager.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartnerRequest(
        @NotBlank(message = "Informe o nome do parceiro")
        @Size(max = 120, message = "Nome do parceiro muito longo")
        String name,

        @Size(max = 60, message = "Categoria do parceiro muito longa")
        String category,

        @Size(max = 200, message = "Descrição do parceiro muito longa")
        String detail,

        @Size(max = 40, message = "Distância muito longa")
        String distance) {
}
