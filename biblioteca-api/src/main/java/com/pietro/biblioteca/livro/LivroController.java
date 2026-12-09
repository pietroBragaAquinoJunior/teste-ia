package com.pietro.biblioteca.livro;

import com.pietro.biblioteca.emprestimo.EmprestimoResponse;
import com.pietro.biblioteca.emprestimo.EmprestimoService;
import com.pietro.biblioteca.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/livros")
public class LivroController {
    private final LivroService livroService;
    private final EmprestimoService emprestimoService;
    private final UsuarioService usuarioService;

    public LivroController(
            LivroService livroService,
            EmprestimoService emprestimoService,
            UsuarioService usuarioService
    ) {
        this.livroService = livroService;
        this.emprestimoService = emprestimoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<LivroResumoResponse> buscar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID bibliotecaId,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Boolean disponivel
    ) {
        return livroService.buscar(q, bibliotecaId, genero, disponivel);
    }

    @GetMapping("/{id}")
    public LivroResponse detalhe(@PathVariable UUID id) {
        return livroService.detalhe(id);
    }

    @GetMapping("/{id}/capa")
    public ResponseEntity<byte[]> capa(@PathVariable UUID id) {
        LivroService.Capa capa = livroService.obterCapa(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(capa.mime()))
                .cacheControl(CacheControl.noCache())
                .body(capa.bytes());
    }

    @PutMapping("/{id}")
    public LivroResponse editar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody LivroRequest request
    ) {
        return livroService.editar(usuarioService.sincronizar(jwt), id, request);
    }

    @PatchMapping("/{id}/disponibilidade")
    public LivroResponse alterarDisponibilidade(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody(required = false) DisponibilidadeRequest request
    ) {
        Boolean disponivel = request == null ? null : request.disponivel();
        return livroService.alterarDisponibilidade(usuarioService.sincronizar(jwt), id, disponivel);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        livroService.excluir(usuarioService.sincronizar(jwt), id);
    }

    @PostMapping("/{id}/emprestimos")
    @ResponseStatus(HttpStatus.CREATED)
    public EmprestimoResponse solicitar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return emprestimoService.solicitar(usuarioService.sincronizar(jwt), id);
    }
}
