package com.pietro.biblioteca.emprestimo;

import com.pietro.biblioteca.livro.Livro;
import com.pietro.biblioteca.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "emprestimo")
@Getter
@Setter
@NoArgsConstructor
public class Emprestimo {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leitor_id", nullable = false)
    private Usuario leitor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEmprestimo status;

    @Column(name = "solicitado_em", nullable = false, updatable = false)
    private Instant solicitadoEm;

    @Column(name = "aprovado_em")
    private Instant aprovadoEm;

    @Column(name = "prazo_em")
    private LocalDate prazoEm;

    @Column(name = "devolvido_em")
    private Instant devolvidoEm;

    @Column(nullable = false)
    private int renovacoes;

    public Emprestimo(Livro livro, Usuario leitor) {
        this.id = UUID.randomUUID();
        this.livro = livro;
        this.leitor = leitor;
        this.status = StatusEmprestimo.SOLICITADO;
        this.solicitadoEm = Instant.now();
        this.renovacoes = 0;
    }

    public boolean isAtrasado() {
        return status == StatusEmprestimo.ATIVO
                && prazoEm != null
                && LocalDate.now(ZoneOffset.UTC).isAfter(prazoEm);
    }

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (solicitadoEm == null) {
            solicitadoEm = Instant.now();
        }
    }
}
