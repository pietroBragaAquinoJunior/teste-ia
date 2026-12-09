package com.pietro.biblioteca.usuario;

import java.time.Instant;
import java.util.UUID;

public record UsuarioResponse(UUID id, String email, String nome, Instant criadoEm) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNome(),
                usuario.getCriadoEm()
        );
    }
}
