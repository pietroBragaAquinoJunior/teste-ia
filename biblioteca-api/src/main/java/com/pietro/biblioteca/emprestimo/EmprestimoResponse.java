package com.pietro.biblioteca.emprestimo;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoResponse(
        UUID id,
        UUID livroId,
        String livroTitulo,
        String livroAutor,
        UUID bibliotecaId,
        String bibliotecaNome,
        UUID leitorId,
        String leitorNome,
        StatusEmprestimo status,
        Instant solicitadoEm,
        Instant aprovadoEm,
        LocalDate prazoEm,
        Instant devolvidoEm,
        int renovacoes,
        boolean atrasado
) {

    public static EmprestimoResponse from(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getLivro().getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getLivro().getAutor(),
                emprestimo.getLivro().getBiblioteca().getId(),
                emprestimo.getLivro().getBiblioteca().getNome(),
                emprestimo.getLeitor().getId(),
                emprestimo.getLeitor().getNome(),
                emprestimo.getStatus(),
                emprestimo.getSolicitadoEm(),
                emprestimo.getAprovadoEm(),
                emprestimo.getPrazoEm(),
                emprestimo.getDevolvidoEm(),
                emprestimo.getRenovacoes(),
                emprestimo.isAtrasado()
        );
    }
}
