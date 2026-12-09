package com.pietro.biblioteca.biblioteca;

import java.time.Instant;
import java.util.UUID;

public record BibliotecaResponse(
        UUID id,
        String nome,
        String descricao,
        int prazoDias,
        UUID donoId,
        String donoNome,
        Instant criadoEm,
        Instant atualizadoEm
) {

    public static BibliotecaResponse from(Biblioteca biblioteca) {
        return new BibliotecaResponse(
                biblioteca.getId(),
                biblioteca.getNome(),
                biblioteca.getDescricao(),
                biblioteca.getPrazoDias(),
                biblioteca.getDono().getId(),
                biblioteca.getDono().getNome(),
                biblioteca.getCriadoEm(),
                biblioteca.getAtualizadoEm()
        );
    }
}
