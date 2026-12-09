package com.pietro.biblioteca.livro;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LivroRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "O autor é obrigatório")
        @Size(max = 150, message = "O autor deve ter no máximo 150 caracteres")
        String autor,

        @Positive(message = "O número de páginas deve ser positivo")
        Integer paginas,

        @Size(max = 20, message = "O ISBN deve ter no máximo 20 caracteres")
        String isbn,

        @Size(max = 120, message = "A editora deve ter no máximo 120 caracteres")
        String editora,

        @Min(value = 1, message = "O ano deve ser maior que zero")
        @Max(value = 2100, message = "O ano deve ser no máximo 2100")
        Integer ano,

        @Size(max = 80, message = "O gênero deve ter no máximo 80 caracteres")
        String genero,

        String sinopse,

        @Size(max = 120, message = "A localização deve ter no máximo 120 caracteres")
        String localizacao,

        EstadoConservacao estadoConservacao,

        String capaBase64,

        @Size(max = 50, message = "O MIME da capa deve ter no máximo 50 caracteres")
        String capaMime
) {
}
