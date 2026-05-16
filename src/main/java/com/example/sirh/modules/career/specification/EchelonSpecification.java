package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.EchelonCriteria;
import com.example.sirh.modules.career.entity.EchelonEntity;
import org.springframework.data.jpa.domain.Specification;

public class EchelonSpecification {

    public static Specification<EchelonEntity> build(EchelonCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("echelon")), g),
                        cb.like(cb.lower(root.get("description")), g)
                ));
            }

            if (c.getEchelon() != null && !c.getEchelon().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("echelon")),
                                "%" + c.getEchelon().toLowerCase() + "%"));
            }

            if (c.getDescription() != null && !c.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")),
                                "%" + c.getDescription().toLowerCase() + "%"));
            }

            if (c.getEchelleId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("echelle").get("id"), c.getEchelleId()));
            }

            return predicates;
        };
    }
}
