package com.pietro.biblioteca.usuario;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public UsuarioResponse me(@AuthenticationPrincipal Jwt jwt) {
        return UsuarioResponse.from(service.sincronizar(jwt));
    }

    @PatchMapping
    public UsuarioResponse atualizar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AtualizarUsuarioRequest request
    ) {
        return UsuarioResponse.from(service.atualizarNome(jwt, request.nome()));
    }
}
