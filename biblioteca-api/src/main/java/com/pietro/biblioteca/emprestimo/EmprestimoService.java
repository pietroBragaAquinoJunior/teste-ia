package com.pietro.biblioteca.emprestimo;

import com.pietro.biblioteca.biblioteca.Biblioteca;
import com.pietro.biblioteca.common.AcessoNegadoException;
import com.pietro.biblioteca.common.ConflitoException;
import com.pietro.biblioteca.common.RecursoNaoEncontradoException;
import com.pietro.biblioteca.common.RegraDeNegocioException;
import com.pietro.biblioteca.livro.Livro;
import com.pietro.biblioteca.livro.LivroRepository;
import com.pietro.biblioteca.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class EmprestimoService {

    private static final List<StatusEmprestimo> EM_ABERTO =
            List.of(StatusEmprestimo.SOLICITADO, StatusEmprestimo.ATIVO);

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository
    ) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public EmprestimoResponse solicitar(Usuario leitor, UUID livroId) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado."));

        if (livro.getBiblioteca().getDono().getId().equals(leitor.getId())) {
            throw new AcessoNegadoException("O dono não pode solicitar empréstimo da própria biblioteca.");
        }
        if (!livro.isDisponivel()
                || emprestimoRepository.existsByLivroIdAndStatus(livroId, StatusEmprestimo.ATIVO)) {
            throw new RegraDeNegocioException("O livro não está disponível para empréstimo.");
        }
        if (emprestimoRepository.existsByLivroIdAndLeitorIdAndStatusIn(livroId, leitor.getId(), EM_ABERTO)) {
            throw new ConflitoException("Você já possui uma solicitação ou empréstimo deste livro.");
        }

        return EmprestimoResponse.from(emprestimoRepository.save(new Emprestimo(livro, leitor)));
    }

    @Transactional
    public EmprestimoResponse aprovar(Usuario dono, UUID id) {
        Emprestimo emprestimo = buscarEntidade(id);
        exigirDono(emprestimo, dono);

        if (emprestimo.getStatus() != StatusEmprestimo.SOLICITADO) {
            throw new RegraDeNegocioException("Apenas solicitações pendentes podem ser aprovadas.");
        }

        Livro livro = emprestimo.getLivro();
        if (!livro.isDisponivel()
                || emprestimoRepository.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO)) {
            throw new RegraDeNegocioException("O livro não está mais disponível para empréstimo.");
        }

        Instant agora = Instant.now();
        Biblioteca biblioteca = livro.getBiblioteca();
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        emprestimo.setAprovadoEm(agora);
        emprestimo.setPrazoEm(LocalDate.now(ZoneOffset.UTC).plusDays(biblioteca.getPrazoDias()));
        livro.setDisponivel(false);

        // RN8: aprovar uma solicitação recusa automaticamente as demais do mesmo livro.
        for (Emprestimo outra : emprestimoRepository.findByLivroIdAndStatus(
                livro.getId(), StatusEmprestimo.SOLICITADO)) {
            if (!outra.getId().equals(emprestimo.getId())) {
                outra.setStatus(StatusEmprestimo.RECUSADO);
            }
        }

        return EmprestimoResponse.from(emprestimo);
    }

    @Transactional
    public EmprestimoResponse recusar(Usuario dono, UUID id) {
        Emprestimo emprestimo = buscarEntidade(id);
        exigirDono(emprestimo, dono);

        if (emprestimo.getStatus() != StatusEmprestimo.SOLICITADO) {
            throw new RegraDeNegocioException("Apenas solicitações pendentes podem ser recusadas.");
        }
        emprestimo.setStatus(StatusEmprestimo.RECUSADO);
        return EmprestimoResponse.from(emprestimo);
    }

    @Transactional
    public EmprestimoResponse cancelar(Usuario leitor, UUID id) {
        Emprestimo emprestimo = buscarEntidade(id);

        if (!emprestimo.getLeitor().getId().equals(leitor.getId())) {
            throw new AcessoNegadoException("Apenas o leitor pode cancelar a própria solicitação.");
        }
        if (emprestimo.getStatus() != StatusEmprestimo.SOLICITADO) {
            throw new RegraDeNegocioException("Apenas solicitações pendentes podem ser canceladas.");
        }
        emprestimo.setStatus(StatusEmprestimo.CANCELADO);
        return EmprestimoResponse.from(emprestimo);
    }

    @Transactional
    public EmprestimoResponse renovar(Usuario leitor, UUID id) {
        Emprestimo emprestimo = buscarEntidade(id);

        if (!emprestimo.getLeitor().getId().equals(leitor.getId())) {
            throw new AcessoNegadoException("Apenas o leitor pode renovar o próprio empréstimo.");
        }
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new RegraDeNegocioException("Apenas empréstimos ativos podem ser renovados.");
        }
        if (emprestimo.getRenovacoes() >= 1) {
            throw new RegraDeNegocioException("O empréstimo já foi renovado uma vez.");
        }
        if (emprestimo.isAtrasado()) {
            throw new RegraDeNegocioException("Empréstimo vencido não pode ser renovado.");
        }

        emprestimo.setRenovacoes(emprestimo.getRenovacoes() + 1);
        emprestimo.setPrazoEm(
                emprestimo.getPrazoEm().plusDays(emprestimo.getLivro().getBiblioteca().getPrazoDias())
        );
        return EmprestimoResponse.from(emprestimo);
    }

    @Transactional
    public EmprestimoResponse devolver(Usuario usuario, UUID id) {
        Emprestimo emprestimo = buscarEntidade(id);

        boolean dono = emprestimo.getLivro().getBiblioteca().getDono().getId().equals(usuario.getId());
        boolean leitor = emprestimo.getLeitor().getId().equals(usuario.getId());
        if (!dono && !leitor) {
            throw new AcessoNegadoException("Apenas o dono ou o leitor podem registrar a devolução.");
        }
        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new RegraDeNegocioException("Apenas empréstimos ativos podem ser devolvidos.");
        }

        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDevolvidoEm(Instant.now());
        emprestimo.getLivro().setDisponivel(true);
        return EmprestimoResponse.from(emprestimo);
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponse> meus(Usuario leitor) {
        return emprestimoRepository.findByLeitorIdOrderBySolicitadoEmDesc(leitor.getId()).stream()
                .map(EmprestimoResponse::from)
                .toList();
    }

    private Emprestimo buscarEntidade(UUID id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo não encontrado."));
    }

    private void exigirDono(Emprestimo emprestimo, Usuario usuario) {
        if (!emprestimo.getLivro().getBiblioteca().getDono().getId().equals(usuario.getId())) {
            throw new AcessoNegadoException("Apenas o dono do livro pode executar esta ação.");
        }
    }
}
