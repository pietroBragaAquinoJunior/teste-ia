package com.pietro.biblioteca.biblioteca;

import com.pietro.biblioteca.common.AcessoNegadoException;
import com.pietro.biblioteca.common.ConflitoException;
import com.pietro.biblioteca.common.RecursoNaoEncontradoException;
import com.pietro.biblioteca.emprestimo.EmprestimoRepository;
import com.pietro.biblioteca.emprestimo.EmprestimoResponse;
import com.pietro.biblioteca.emprestimo.StatusEmprestimo;
import com.pietro.biblioteca.livro.LivroRepository;
import com.pietro.biblioteca.livro.LivroResumoResponse;
import com.pietro.biblioteca.livro.LivroSpecifications;
import com.pietro.biblioteca.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
public class BibliotecaService {

    private static final int PRAZO_PADRAO = 14;

    private final BibliotecaRepository bibliotecaRepository;
    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public BibliotecaService(
            BibliotecaRepository bibliotecaRepository,
            LivroRepository livroRepository,
            EmprestimoRepository emprestimoRepository
    ) {
        this.bibliotecaRepository = bibliotecaRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional
    public BibliotecaResponse criar(Usuario dono, BibliotecaRequest request) {
        if (bibliotecaRepository.existsByDonoId(dono.getId())) {
            throw new ConflitoException("Você já possui uma biblioteca.");
        }
        int prazo = request.prazoDias() == null ? PRAZO_PADRAO : request.prazoDias();
        Biblioteca biblioteca = new Biblioteca(
                dono,
                request.nome().trim(),
                normalizar(request.descricao()),
                prazo
        );
        return BibliotecaResponse.from(bibliotecaRepository.save(biblioteca));
    }

    @Transactional
    public BibliotecaResponse atualizar(Usuario usuario, UUID id, BibliotecaRequest request) {
        Biblioteca biblioteca = buscarEntidade(id);
        exigirDono(biblioteca, usuario);
        biblioteca.setNome(request.nome().trim());
        biblioteca.setDescricao(normalizar(request.descricao()));
        if (request.prazoDias() != null) {
            biblioteca.setPrazoDias(request.prazoDias());
        }
        return BibliotecaResponse.from(biblioteca);
    }

    @Transactional(readOnly = true)
    public List<BibliotecaResponse> listar(String q) {
        return bibliotecaRepository.findAll(BibliotecaSpecifications.comTexto(normalizar(q))).stream()
                .map(BibliotecaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BibliotecaResponse detalhe(UUID id) {
        return BibliotecaResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public BibliotecaResponse minha(Usuario usuario) {
        return BibliotecaResponse.from(buscarPorDono(usuario));
    }

    @Transactional(readOnly = true)
    public List<LivroResumoResponse> livros(UUID bibliotecaId, String q, String genero, Boolean disponivel) {
        buscarEntidade(bibliotecaId);
        return livroRepository.findAll(
                        LivroSpecifications.filtro(normalizar(q), bibliotecaId, normalizar(genero), disponivel)
                ).stream()
                .map(LivroResumoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> solicitacoesPendentes(Usuario dono) {
        buscarPorDono(dono);
        return emprestimoRepository.findByDonoIdAndStatus(dono.getId(), StatusEmprestimo.SOLICITADO).stream()
                .map(EmprestimoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> emprestimos(Usuario dono) {
        buscarPorDono(dono);
        return emprestimoRepository.findByDonoId(dono.getId()).stream()
                .map(EmprestimoResponse::from)
                .toList();
    }

    private Biblioteca buscarEntidade(UUID id) {
        return bibliotecaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Biblioteca não encontrada."));
    }

    private Biblioteca buscarPorDono(Usuario dono) {
        return bibliotecaRepository.findByDonoId(dono.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Você ainda não possui uma biblioteca."));
    }

    private void exigirDono(Biblioteca biblioteca, Usuario usuario) {
        if (!biblioteca.getDono().getId().equals(usuario.getId())) {
            throw new AcessoNegadoException("Apenas o dono pode alterar esta biblioteca.");
        }
    }

    private String normalizar(String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }
}
