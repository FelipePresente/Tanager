package tanager.event.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Informe o nome da categoria")
        @Size(max = 60, message = "Nome muito longo")
        String name,

        @Pattern(regexp = "^#([0-9a-fA-F]{6})$", message = "Use uma cor no formato #RRGGBB")
        String color,

        @Min(value = 0, message = "A ordem deve ser positiva")
        @Max(value = 999, message = "A ordem deve ser menor que 1000")
        int sortOrder) {
}
