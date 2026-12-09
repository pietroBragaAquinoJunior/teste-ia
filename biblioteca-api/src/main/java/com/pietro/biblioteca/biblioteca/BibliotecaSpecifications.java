package com.pietro.biblioteca.biblioteca;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class BibliotecaSpecifications {

    private BibliotecaSpecifications() {
    }

    public static Specification<Biblioteca> comTexto(String q) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            if (q != null) {
                String like = "%" + q.toLowerCase() + "%";
                predicados.add(cb.or(
                        cb.like(cb.lower(root.get("nome")), like),
                        cb.like(cb.lower(root.get("descricao")), like)
                ));
            }
            query.orderBy(cb.asc(root.get("nome")));
            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
