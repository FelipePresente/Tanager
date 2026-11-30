package tanager.news.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleRequest(
        @NotBlank(message = "Informe o título")
        @Size(max = 160, message = "O título deve ter no máximo 160 caracteres")
        String title,

        @NotBlank(message = "Informe o resumo")
        @Size(max = 300, message = "O resumo deve ter no máximo 300 caracteres")
        String excerpt,

        @NotBlank(message = "Informe o conteúdo")
        @Size(max = 40000, message = "O conteúdo é muito longo")
        String body,

        @NotBlank(message = "Informe a categoria")
        @Size(max = 60, message = "Categoria muito longa")
        String category,

        @Size(max = 500, message = "URL da imagem muito longa")
        String coverImageUrl,

        Boolean publish) {
}
