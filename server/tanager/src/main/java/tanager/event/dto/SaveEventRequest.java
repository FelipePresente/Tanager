package tanager.event.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tanager.event.PriceType;

public record SaveEventRequest(
        @NotBlank(message = "Informe o título")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String title,

        @NotBlank(message = "Informe a descrição")
        @Size(max = 8000, message = "A descrição deve ter no máximo 8000 caracteres")
        String description,

        @NotBlank(message = "Informe a categoria")
        String categorySlug,

        @NotNull(message = "Informe o local")
        @Valid
        VenueRequest venue,

        @NotNull(message = "Informe o início")
        Instant startsAt,

        @NotNull(message = "Informe o término")
        Instant endsAt,

        @NotNull(message = "Informe o tipo de preço")
        PriceType priceType,

        Integer priceCents,

        @NotBlank(message = "Informe o texto de preço")
        @Size(max = 60, message = "Texto de preço muito longo")
        String priceLabel,

        @Size(max = 500, message = "URL da imagem muito longa")
        String coverImageUrl,

        @NotBlank(message = "Informe a organização responsável")
        @Size(max = 120, message = "Nome da organização muito longo")
        String organizerName,

        List<@NotBlank String> accessibilityTagSlugs,

        List<@NotNull @Valid PartnerRequest> partners) {
}
