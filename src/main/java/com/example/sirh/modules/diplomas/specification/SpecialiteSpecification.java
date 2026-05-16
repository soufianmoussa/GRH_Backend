package com.example.sirh.modules.diplomas.specification;

import com.example.sirh.modules.diplomas.criteria.SpecialiteCriteria;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import org.springframework.data.jpa.domain.Specification;

public class SpecialiteSpecification {

    public static Specification<SpecialiteEntity> build(SpecialiteCriteria c) {
        return (root, query, cb) -> {
            var p = cb.conjunction();
            if (c == null) return p;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                p = cb.and(p, cb.or(
                        cb.like(cb.lower(root.get("code")), g),
                        cb.like(cb.lower(root.get("libelle")), g)
                ));
            }

            if (c.getCode() != null && !c.getCode().isBlank()) {
                p = cb.and(p, cb.like(cb.lower(root.get("code")),
                        "%" + c.getCode().toLowerCase() + "%"));
            }

            if (c.getLibelle() != null && !c.getLibelle().isBlank()) {
                p = cb.and(p, cb.like(cb.lower(root.get("libelle")),
                        "%" + c.getLibelle().toLowerCase() + "%"));
            }

            if (c.getFormationInitialeId() != null) {
                p = cb.and(p, cb.equal(root.join("formationInitiale").get("id"), c.getFormationInitialeId()));
            }

            return p;
        };
    }
}
