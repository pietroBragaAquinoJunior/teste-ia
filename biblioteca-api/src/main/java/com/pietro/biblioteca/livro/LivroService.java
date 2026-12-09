package com.pietro.biblioteca.livro;

import com.pietro.biblioteca.biblioteca.Biblioteca;
import com.pietro.biblioteca.biblioteca.BibliotecaRepository;
import com.pietro.biblioteca.common.AcessoNegadoException;
import com.pietro.biblioteca.common.RecursoNaoEncontradoException;
import com.pietro.biblioteca.common.RegraDeNegocioException;
import com.pietro.biblioteca.emprestimo.EmprestimoRepository;
import com.pietro.biblioteca.emprestimo.StatusEmprestimo;
import com.pietro.biblioteca.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class LivroService {

    public record Capa(byte[] bytes, String mime) {
    }

    private static final int CAPA_MAX_BYTES = 2 * 1024 * 1024;
    private static final Set<String> CAPA_MIMES = Set.of("image/jpeg", "image/png", "image/webp");

    private final LivroRepository livroRepository;
    private final BibliotecaRepository bibliotecaRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(
            LivroRepository livroRepository,
            BibliotecaRepository bibliotecaRepository,
            EmprestimoRepository emprestimoRepository
    ) {
        this.livroRepository = livroRepository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional
    public LivroResponse cadastrar(Usuario usuario, UUID bibliotecaId, LivroRequest request) {
        Biblioteca biblioteca = bibliotecaRepository.findById(bibliotecaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Biblioteca não encontrada."));
        exigirDono(biblioteca, usuario);

        Livro livro = new Livro();
        livro.setBiblioteca(biblioteca);
        livro.setDisponivel(true);
        aplicar(livro, request);
        return LivroResponse.from(livroRepository.save(livro));
    }

    @Transactional
    public LivroResponse editar(Usuario usuario, UUID id, LivroRequest request) {
        Livro livro = buscarEntidade(id);
        exigirDono(livro.getBiblioteca(), usuario);
        aplicar(livro, request);
        return LivroResponse.from(livro);
    }

    @Transactional
    public LivroResponse alterarDisponibilidade(Usuario usuario, UUID id, Boolean disponivel) {
        Livro livro = buscarEntidade(id);
        exigirDono(livro.getBiblioteca(), usuario);

        if (emprestimoRepository.existsByLivroIdAndStatus(id, StatusEmprestimo.ATIVO)) {
            throw new RegraDeNegocioException(
                    "Livro com empréstimo ativo não pode ter a disponibilidade alterada."
            );
        }

        boolean novoValor = disponivel == null ? !livro.isDisponivel() : disponivel;
        livro.setDisponivel(novoValor);
        return LivroResponse.from(livro);
    }

    @Transactional
    public void excluir(Usuario usuario, UUID id) {
        Livro livro = buscarEntidade(id);
        exigirDono(livro.getBiblioteca(), usuario);

        if (emprestimoRepository.existsByLivroId(id)) {
            throw new RegraDeNegocioException(
                    "Livro com histórico de empréstimos não pode ser excluído. Marque-o como indisponível."
            );
        }
        livroRepository.delete(livro);
    }

    @Transactional(readOnly = true)
    public List<LivroResumoResponse> buscar(String q, UUID bibliotecaId, String genero, Boolean disponivel) {
        return livroRepository.findAll(
                        LivroSpecifications.filtro(normalizar(q), bibliotecaId, normalizar(genero), disponivel)
                ).stream()
                .map(LivroResumoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LivroResponse detalhe(UUID id) {
        return LivroResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Capa obterCapa(UUID id) {
        Livro livro = buscarEntidade(id);
        if (livro.getCapaBase64() == null || livro.getCapaMime() == null) {
            throw new RecursoNaoEncontradoException("Este livro não possui capa.");
        }
        return new Capa(Base64.getDecoder().decode(livro.getCapaBase64()), livro.getCapaMime());
    }

    private void aplicar(Livro livro, LivroRequest request) {
        livro.setTitulo(request.titulo().trim());
        livro.setAutor(request.autor().trim());
        livro.setPaginas(request.paginas());
        livro.setIsbn(normalizar(request.isbn()));
        livro.setEditora(normalizar(request.editora()));
        livro.setAno(request.ano());
        livro.setGenero(normalizar(request.genero()));
        livro.setSinopse(normalizar(request.sinopse()));
        livro.setLocalizacao(normalizar(request.localizacao()));
        livro.setEstadoConservacao(request.estadoConservacao());
        aplicarCapa(livro, request);
    }

    private void aplicarCapa(Livro livro, LivroRequest request) {
        String base64 = request.capaBase64();
        String mime = normalizar(request.capaMime());

        if (!StringUtils.hasText(base64) && mime == null) {
            livro.setCapaBase64(null);
            livro.setCapaMime(null);
            return;
        }
        if (!StringUtils.hasText(base64) || mime == null) {
            throw new RegraDeNegocioException("A capa e o tipo MIME devem ser informados juntos.");
        }
        if (!CAPA_MIMES.contains(mime)) {
            throw new RegraDeNegocioException("A capa deve ser JPEG, PNG ou WebP.");
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException ex) {
            throw new RegraDeNegocioException("A capa não está em base64 válido.");
        }
        if (bytes.length > CAPA_MAX_BYTES) {
            throw new RegraDeNegocioException("A capa deve ter no máximo 2 MB.");
        }

        livro.setCapaBase64(base64);
        livro.setCapaMime(mime);
    }

    private Livro buscarEntidade(UUID id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado."));
    }

    private void exigirDono(Biblioteca biblioteca, Usuario usuario) {
        if (!biblioteca.getDono().getId().equals(usuario.getId())) {
            throw new AcessoNegadoException("Apenas o dono pode alterar este livro.");
        }
    }

    private String normalizar(String valor) {
        return StringUtils.hasText(valor) ? valor.trim() : null;
    }
}
