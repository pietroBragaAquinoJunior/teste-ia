package com.pietro.biblioteca.livro;

import com.pietro.biblioteca.biblioteca.Biblioteca;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "livro")
@Getter
@Setter
@NoArgsConstructor
public class Livro {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "biblioteca_id", nullable = false)
    private Biblioteca biblioteca;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 150)
    private String autor;

    private Integer paginas;

    @Column(length = 20)
    private String isbn;

    @Column(length = 120)
    private String editora;

    private Integer ano;

    @Column(length = 80)
    private String genero;

    @Column(columnDefinition = "text")
    private String sinopse;

    @Column(length = 120)
    private String localizacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_conservacao", length = 20)
    private EstadoConservacao estadoConservacao;

    @Column(name = "capa_base64", columnDefinition = "text")
    private String capaBase64;

    @Column(name = "capa_mime", length = 50)
    private String capaMime;

    @Column(nullable = false)
    private boolean disponivel = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        Instant agora = Instant.now();
        if (criadoEm == null) {
            criadoEm = agora;
        }
        atualizadoEm = agora;
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = Instant.now();
    }
}
