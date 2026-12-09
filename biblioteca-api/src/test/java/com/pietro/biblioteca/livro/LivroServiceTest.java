package com.pietro.biblioteca.livro;

import com.pietro.biblioteca.biblioteca.Biblioteca;
import com.pietro.biblioteca.biblioteca.BibliotecaRepository;
import com.pietro.biblioteca.common.AcessoNegadoException;
import com.pietro.biblioteca.common.RegraDeNegocioException;
import com.pietro.biblioteca.emprestimo.EmprestimoRepository;
import com.pietro.biblioteca.emprestimo.StatusEmprestimo;
import com.pietro.biblioteca.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LivroServiceTest {

    private static final int CAPA_MAX_BYTES = 2 * 1024 * 1024;

    private LivroRepository livroRepository;
    private BibliotecaRepository bibliotecaRepository;
    private EmprestimoRepository emprestimoRepository;
    private LivroService service;

    private Usuario dono;
    private Biblioteca biblioteca;
    private Livro livro;

    @BeforeEach
    void setUp() {
        livroRepository = mock(LivroRepository.class);
        bibliotecaRepository = mock(BibliotecaRepository.class);
        emprestimoRepository = mock(EmprestimoRepository.class);
        service = new LivroService(livroRepository, bibliotecaRepository, emprestimoRepository);

        dono = new Usuario("sub-dono", "dono@exemplo.com", "Dono");
        biblioteca = new Biblioteca(dono, "Minha Biblioteca", null, 14);
        livro = new Livro();
        livro.setId(UUID.randomUUID());
        livro.setBiblioteca(biblioteca);
        livro.setTitulo("Livro");
        livro.setAutor("Autor");
        livro.setDisponivel(true);
    }

    @Test
    void cadastraLivroApenasComTituloEAutor() {
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));
        when(livroRepository.save(any(Livro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LivroResponse response = service.cadastrar(dono, biblioteca.getId(), request(null, null));

        assertEquals("Livro", response.titulo());
        assertEquals("Autor", response.autor());
        assertTrue(response.disponivel());
    }

    @Test
    void rejeitaCapaAcimaDeDoisMegabytes() {
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));
        String base64Grande = Base64.getEncoder().encodeToString(new byte[CAPA_MAX_BYTES + 1]);

        assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(dono, biblioteca.getId(), request(base64Grande, "image/png")));
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void rejeitaMimeDeCapaNaoSuportado() {
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));
        String base64 = Base64.getEncoder().encodeToString(new byte[]{1, 2, 3});

        assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(dono, biblioteca.getId(), request(base64, "image/gif")));
    }

    @Test
    void rejeitaCapaSemMime() {
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));
        String base64 = Base64.getEncoder().encodeToString(new byte[]{1, 2, 3});

        assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(dono, biblioteca.getId(), request(base64, null)));
    }

    @Test
    void aceitaCapaValida() {
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));
        when(livroRepository.save(any(Livro.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String base64 = Base64.getEncoder().encodeToString(new byte[]{1, 2, 3});

        LivroResponse response = service.cadastrar(dono, biblioteca.getId(), request(base64, "image/jpeg"));

        assertEquals(base64, response.capaBase64());
        assertEquals("image/jpeg", response.capaMime());
    }

    @Test
    void naoCadastraLivroEmBibliotecaDeOutroDono() {
        Usuario outro = new Usuario("sub-outro", "outro@exemplo.com", "Outro");
        when(bibliotecaRepository.findById(biblioteca.getId())).thenReturn(Optional.of(biblioteca));

        assertThrows(AcessoNegadoException.class,
                () -> service.cadastrar(outro, biblioteca.getId(), request(null, null)));
    }

    @Test
    void naoIndisponibilizaLivroComEmprestimoAtivo() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO))
                .thenReturn(true);

        assertThrows(RegraDeNegocioException.class,
                () -> service.alterarDisponibilidade(dono, livro.getId(), false));
    }

    @Test
    void alternaDisponibilidadeQuandoNaoHaEmprestimoAtivo() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO))
                .thenReturn(false);

        LivroResponse response = service.alterarDisponibilidade(dono, livro.getId(), null);

        assertFalse(response.disponivel());
    }

    @Test
    void naoExcluiLivroComHistorico() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroId(livro.getId())).thenReturn(true);

        assertThrows(RegraDeNegocioException.class, () -> service.excluir(dono, livro.getId()));
        verify(livroRepository, never()).delete(any(Livro.class));
    }

    @Test
    void excluiLivroSemHistorico() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroId(livro.getId())).thenReturn(false);

        service.excluir(dono, livro.getId());

        verify(livroRepository).delete(livro);
    }

    private LivroRequest request(String capaBase64, String capaMime) {
        return new LivroRequest(
                "Livro",
                "Autor",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                capaBase64,
                capaMime
        );
    }
}
