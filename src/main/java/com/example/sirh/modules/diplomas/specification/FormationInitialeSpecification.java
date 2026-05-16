package com.example.sirh.modules.diplomas.specification;

import com.example.sirh.modules.diplomas.criteria.FormationInitialeCriteria;
import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import org.springframework.data.jpa.domain.Specification;

public class FormationInitialeSpecification {

    public static Specification<FormationInitialeEntity> build(FormationInitialeCriteria c) {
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

            return p;
        };
    }
}
