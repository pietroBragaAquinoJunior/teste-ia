package com.pietro.biblioteca.biblioteca;

import com.pietro.biblioteca.emprestimo.EmprestimoResponse;
import com.pietro.biblioteca.livro.LivroRequest;
import com.pietro.biblioteca.livro.LivroResponse;
import com.pietro.biblioteca.livro.LivroResumoResponse;
import com.pietro.biblioteca.livro.LivroService;
import com.pietro.biblioteca.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/bibliotecas")
public class BibliotecaController {

    private final BibliotecaService bibliotecaService;
    private final LivroService livroService;
    private final UsuarioService usuarioService;

    public BibliotecaController(
            BibliotecaService bibliotecaService,
            LivroService livroService,
            UsuarioService usuarioService
    ) {
        this.bibliotecaService = bibliotecaService;
        this.livroService = livroService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<BibliotecaResponse> listar(@RequestParam(required = false) String q) {
        return bibliotecaService.listar(q);
    }

    @GetMapping("/minha")
    public BibliotecaResponse minha(@AuthenticationPrincipal Jwt jwt) {
        return bibliotecaService.minha(usuarioService.sincronizar(jwt));
    }

    @GetMapping("/minha/solicitacoes")
    public List<EmprestimoResponse> solicitacoes(@AuthenticationPrincipal Jwt jwt) {
        return bibliotecaService.solicitacoesPendentes(usuarioService.sincronizar(jwt));
    }

    @GetMapping("/minha/emprestimos")
    public List<EmprestimoResponse> emprestimos(@AuthenticationPrincipal Jwt jwt) {
        return bibliotecaService.emprestimos(usuarioService.sincronizar(jwt));
    }

    @GetMapping("/{id}")
    public BibliotecaResponse detalhe(@PathVariable UUID id) {
        return bibliotecaService.detalhe(id);
    }

    @GetMapping("/{id}/livros")
    public List<LivroResumoResponse> livros(
            @PathVariable UUID id,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Boolean disponivel
    ) {
        return bibliotecaService.livros(id, q, genero, disponivel);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BibliotecaResponse criar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BibliotecaRequest request
    ) {
        return bibliotecaService.criar(usuarioService.sincronizar(jwt), request);
    }

    @PostMapping("/{id}/livros")
    @ResponseStatus(HttpStatus.CREATED)
    public LivroResponse cadastrarLivro(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody LivroRequest request
    ) {
        return livroService.cadastrar(usuarioService.sincronizar(jwt), id, request);
    }

    @PutMapping("/{id}")
    public BibliotecaResponse atualizar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody BibliotecaRequest request
    ) {
        return bibliotecaService.atualizar(usuarioService.sincronizar(jwt), id, request);
    }
}
