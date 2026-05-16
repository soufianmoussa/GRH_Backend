package com.example.sirh.specification.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.UniteStructurelleCriteria;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class UniteStructurelleSpecification {

    public static Specification<UniteStructurelleEntity> build(UniteStructurelleCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("code")), g),
                        cb.like(cb.lower(root.get("abreviation")), g),
                        cb.like(cb.lower(root.get("libelle")), g)
                ));
            }

            if (c.getCode() != null && !c.getCode().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("code")), "%" + c.getCode().toLowerCase() + "%"));
            }

            if (c.getAbreviation() != null && !c.getAbreviation().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("abreviation")), "%" + c.getAbreviation().toLowerCase() + "%"));
            }

            if (c.getLibelle() != null && !c.getLibelle().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("libelle")), "%" + c.getLibelle().toLowerCase() + "%"));
            }

            if (c.getType() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("type"), c.getType()));
            }

            if (c.getParentId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("parent").get("id"), c.getParentId()));
            }

            return predicates;
        };
    }
}