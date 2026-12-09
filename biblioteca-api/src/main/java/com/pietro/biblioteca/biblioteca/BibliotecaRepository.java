package com.pietro.biblioteca.biblioteca;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface BibliotecaRepository
        extends JpaRepository<Biblioteca, UUID>, JpaSpecificationExecutor<Biblioteca> {

    Optional<Biblioteca> findByDonoId(UUID donoId);

    boolean existsByDonoId(UUID donoId);
}
