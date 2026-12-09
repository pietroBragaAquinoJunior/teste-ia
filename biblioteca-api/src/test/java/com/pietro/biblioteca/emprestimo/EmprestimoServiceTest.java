package com.pietro.biblioteca.emprestimo;

import com.pietro.biblioteca.biblioteca.Biblioteca;
import com.pietro.biblioteca.common.AcessoNegadoException;
import com.pietro.biblioteca.common.ConflitoException;
import com.pietro.biblioteca.common.RegraDeNegocioException;
import com.pietro.biblioteca.livro.Livro;
import com.pietro.biblioteca.livro.LivroRepository;
import com.pietro.biblioteca.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EmprestimoServiceTest {

    private static final int PRAZO = 14;

    private EmprestimoRepository emprestimoRepository;
    private LivroRepository livroRepository;
    private EmprestimoService service;

    private Usuario dono;
    private Usuario leitor;
    private Biblioteca biblioteca;
    private Livro livro;

    @BeforeEach
    void setUp() {
        emprestimoRepository = mock(EmprestimoRepository.class);
        livroRepository = mock(LivroRepository.class);
        service = new EmprestimoService(emprestimoRepository, livroRepository);

        dono = new Usuario("sub-dono", "dono@exemplo.com", "Dono");
        leitor = new Usuario("sub-leitor", "leitor@exemplo.com", "Leitor");
        biblioteca = new Biblioteca(dono, "Biblioteca do Dono", null, PRAZO);
        livro = new Livro();
        livro.setId(UUID.randomUUID());
        livro.setBiblioteca(biblioteca);
        livro.setTitulo("Dom Casmurro");
        livro.setAutor("Machado de Assis");
        livro.setDisponivel(true);
    }

    @Test
    void donoNaoPodeSolicitarEmprestimoDaPropriaBiblioteca() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));

        assertThrows(AcessoNegadoException.class, () -> service.solicitar(dono, livro.getId()));
    }

    @Test
    void naoSolicitaLivroIndisponivel() {
        livro.setDisponivel(false);
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));

        assertThrows(RegraDeNegocioException.class, () -> service.solicitar(leitor, livro.getId()));
    }

    @Test
    void naoSolicitaDuasVezesOMesmoLivro() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO))
                .thenReturn(false);
        when(emprestimoRepository.existsByLivroIdAndLeitorIdAndStatusIn(
                livro.getId(), leitor.getId(),
                List.of(StatusEmprestimo.SOLICITADO, StatusEmprestimo.ATIVO)))
                .thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.solicitar(leitor, livro.getId()));
    }

    @Test
    void solicitacaoValidaNasceComoSolicitado() {
        when(livroRepository.findById(livro.getId())).thenReturn(Optional.of(livro));
        when(emprestimoRepository.save(any(Emprestimo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmprestimoResponse response = service.solicitar(leitor, livro.getId());

        assertEquals(StatusEmprestimo.SOLICITADO, response.status());
        assertEquals(livro.getId(), response.livroId());
        assertEquals(leitor.getId(), response.leitorId());
    }

    @Test
    void aprovacaoAtivaEmprestimoDefinePrazoEIndisponibilizaLivro() {
        Emprestimo emprestimo = new Emprestimo(livro, leitor);
        Emprestimo outra = new Emprestimo(livro, new Usuario("sub-outro", "outro@exemplo.com", "Outro"));

        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));
        when(emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO))
                .thenReturn(false);
        when(emprestimoRepository.findByLivroIdAndStatus(livro.getId(), StatusEmprestimo.SOLICITADO))
                .thenReturn(List.of(emprestimo, outra));

        EmprestimoResponse response = service.aprovar(dono, emprestimo.getId());

        assertEquals(StatusEmprestimo.ATIVO, response.status());
        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
        assertEquals(LocalDate.now(ZoneOffset.UTC).plusDays(PRAZO), emprestimo.getPrazoEm());
        assertFalse(livro.isDisponivel());
        assertEquals(StatusEmprestimo.RECUSADO, outra.getStatus());
        assertTrue(response.renovacoes() == 0);
    }

    @Test
    void naoAprovaSolicitacaoDeOutraBiblioteca() {
        Emprestimo emprestimo = new Emprestimo(livro, leitor);
        Usuario outroDono = new Usuario("sub-outro-dono", "outro-dono@exemplo.com", "Outro Dono");
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(AcessoNegadoException.class, () -> service.aprovar(outroDono, emprestimo.getId()));
    }

    @Test
    void renovacaoSomaPrazoQuandoPermitida() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).plusDays(2), 0);
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        EmprestimoResponse response = service.renovar(leitor, emprestimo.getId());

        assertEquals(1, response.renovacoes());
        assertEquals(emprestimo.getPrazoEm(), response.prazoEm());
    }

    @Test
    void naoRenovaDuasVezes() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).plusDays(2), 1);
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(RegraDeNegocioException.class, () -> service.renovar(leitor, emprestimo.getId()));
    }

    @Test
    void naoRenovaEmprestimoVencido() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).minusDays(1), 0);
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(RegraDeNegocioException.class, () -> service.renovar(leitor, emprestimo.getId()));
    }

    @Test
    void naoRenovaEmprestimoDeOutroLeitor() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).plusDays(2), 0);
        Usuario outro = new Usuario("sub-outro", "outro@exemplo.com", "Outro");
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(AcessoNegadoException.class, () -> service.renovar(outro, emprestimo.getId()));
    }

    @Test
    void cancelamentoSoPeloProprioLeitorEPendente() {
        Emprestimo emprestimo = new Emprestimo(livro, leitor);
        Usuario outro = new Usuario("sub-outro", "outro@exemplo.com", "Outro");
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(AcessoNegadoException.class, () -> service.cancelar(outro, emprestimo.getId()));

        EmprestimoResponse response = service.cancelar(leitor, emprestimo.getId());
        assertEquals(StatusEmprestimo.CANCELADO, response.status());
    }

    @Test
    void devolucaoLiberaLivro() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).plusDays(5), 0);
        livro.setDisponivel(false);
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        EmprestimoResponse response = service.devolver(leitor, emprestimo.getId());

        assertEquals(StatusEmprestimo.DEVOLVIDO, response.status());
        assertTrue(livro.isDisponivel());
        assertFalse(response.atrasado());
    }

    @Test
    void naoDevolveEmprestimoDeTerceiro() {
        Emprestimo emprestimo = emprestimoAtivo(LocalDate.now(ZoneOffset.UTC).plusDays(5), 0);
        Usuario outro = new Usuario("sub-outro", "outro@exemplo.com", "Outro");
        when(emprestimoRepository.findById(emprestimo.getId())).thenReturn(Optional.of(emprestimo));

        assertThrows(AcessoNegadoException.class, () -> service.devolver(outro, emprestimo.getId()));
    }

    private Emprestimo emprestimoAtivo(LocalDate prazo, int renovacoes) {
        Emprestimo emprestimo = new Emprestimo(livro, leitor);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        emprestimo.setPrazoEm(prazo);
        emprestimo.setRenovacoes(renovacoes);
        livro.setDisponivel(false);
        return emprestimo;
    }
}
