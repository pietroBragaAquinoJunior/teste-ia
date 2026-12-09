package com.pietro.biblioteca.livro;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LivroSpecifications {

    private LivroSpecifications() {
    }

    public static Specification<Livro> filtro(String q, UUID bibliotecaId, String genero, Boolean disponivel) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (q != null) {
                String like = "%" + q.toLowerCase() + "%";
                predicados.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), like),
                        cb.like(cb.lower(root.get("autor")), like),
                        cb.like(cb.lower(root.get("isbn")), like)
                ));
            }
            if (bibliotecaId != null) {
                predicados.add(cb.equal(root.get("biblioteca").get("id"), bibliotecaId));
            }
            if (genero != null) {
                predicados.add(cb.equal(cb.lower(root.get("genero")), genero.toLowerCase()));
            }
            if (disponivel != null) {
                predicados.add(cb.equal(root.get("disponivel"), disponivel));
            }

            query.orderBy(cb.asc(root.get("titulo")));
            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
