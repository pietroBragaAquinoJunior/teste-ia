package com.pietro.biblioteca.biblioteca;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BibliotecaRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String descricao,

        @Min(value = 1, message = "O prazo deve ser de pelo menos 1 dia")
        @Max(value = 90, message = "O prazo deve ser de no máximo 90 dias")
        Integer prazoDias
) {
}
