package com.pietro.biblioteca.emprestimo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, UUID> {

    List<Emprestimo> findByLeitorIdOrderBySolicitadoEmDesc(UUID leitorId);

    List<Emprestimo> findByLivroIdAndStatus(UUID livroId, StatusEmprestimo status);

    @Query("""
            select e from Emprestimo e
            where e.livro.biblioteca.dono.id = :donoId
              and e.status = :status
            order by e.solicitadoEm
            """)
    List<Emprestimo> findByDonoIdAndStatus(@Param("donoId") UUID donoId, @Param("status") StatusEmprestimo status);

    @Query("""
            select e from Emprestimo e
            where e.livro.biblioteca.dono.id = :donoId
            order by e.solicitadoEm desc
            """)
    List<Emprestimo> findByDonoId(@Param("donoId") UUID donoId);

    boolean existsByLivroIdAndStatus(UUID livroId, StatusEmprestimo status);

    boolean existsByLivroId(UUID livroId);

    boolean existsByLivroIdAndLeitorIdAndStatusIn(
            UUID livroId,
            UUID leitorId,
            Collection<StatusEmprestimo> statuses
    );

    Optional<Emprestimo> findByIdAndLeitorId(UUID id, UUID leitorId);
}
