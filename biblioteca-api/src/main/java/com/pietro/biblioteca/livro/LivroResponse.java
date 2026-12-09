package com.pietro.biblioteca.livro;

import java.time.Instant;
import java.util.UUID;

public record LivroResponse(
        UUID id,
        UUID bibliotecaId,
        String bibliotecaNome,
        String titulo,
        String autor,
        Integer paginas,
        String isbn,
        String editora,
        Integer ano,
        String genero,
        String sinopse,
        String localizacao,
        EstadoConservacao estadoConservacao,
        String capaBase64,
        String capaMime,
        boolean disponivel,
        boolean temCapa,
        Instant criadoEm,
        Instant atualizadoEm
) {

    public static LivroResponse from(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getBiblioteca().getId(),
                livro.getBiblioteca().getNome(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getPaginas(),
                livro.getIsbn(),
                livro.getEditora(),
                livro.getAno(),
                livro.getGenero(),
                livro.getSinopse(),
                livro.getLocalizacao(),
                livro.getEstadoConservacao(),
                livro.getCapaBase64(),
                livro.getCapaMime(),
                livro.isDisponivel(),
                livro.getCapaBase64() != null,
                livro.getCriadoEm(),
                livro.getAtualizadoEm()
        );
    }
}
