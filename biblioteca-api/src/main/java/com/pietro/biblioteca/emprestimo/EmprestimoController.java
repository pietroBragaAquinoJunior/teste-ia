package com.pietro.biblioteca.emprestimo;

import com.pietro.biblioteca.usuario.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final UsuarioService usuarioService;

    public EmprestimoController(EmprestimoService emprestimoService, UsuarioService usuarioService) {
        this.emprestimoService = emprestimoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public List<EmprestimoResponse> meus(@AuthenticationPrincipal Jwt jwt) {
        return emprestimoService.meus(usuarioService.sincronizar(jwt));
    }

    @PostMapping("/{id}/cancelamento")
    public EmprestimoResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.cancelar(usuarioService.sincronizar(jwt), id);
    }

    @PostMapping("/{id}/aprovacao")
    public EmprestimoResponse aprovar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.aprovar(usuarioService.sincronizar(jwt), id);
    }

    @PostMapping("/{id}/recusa")
    public EmprestimoResponse recusar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.recusar(usuarioService.sincronizar(jwt), id);
    }

    @PostMapping("/{id}/renovacao")
    public EmprestimoResponse renovar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.renovar(usuarioService.sincronizar(jwt), id);
    }

    @PostMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.devolver(usuarioService.sincronizar(jwt), id);
    }
}
