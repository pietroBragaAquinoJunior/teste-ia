package com.pietro.biblioteca.livro;

import java.util.UUID;

public record LivroResumoResponse(
        UUID id,
        UUID bibliotecaId,
        String bibliotecaNome,
        String titulo,
        String autor,
        String genero,
        Integer ano,
        EstadoConservacao estadoConservacao,
        boolean disponivel,
        boolean temCapa
) {

    public static LivroResumoResponse from(Livro livro) {
        return new LivroResumoResponse(
                livro.getId(),
                livro.getBiblioteca().getId(),
                livro.getBiblioteca().getNome(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getGenero(),
                livro.getAno(),
                livro.getEstadoConservacao(),
                livro.isDisponivel(),
                livro.getCapaBase64() != null
        );
    }
}
