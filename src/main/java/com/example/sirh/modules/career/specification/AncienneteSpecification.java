package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.AncienneteCriteria;
import com.example.sirh.modules.career.entity.AncienneteEntity;
import org.springframework.data.jpa.domain.Specification;

public class AncienneteSpecification {

    public static Specification<AncienneteEntity> build(AncienneteCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;


            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g)
                ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getAdmin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("admin"), c.getAdmin()));
            }

            if (c.getCadre() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("cadre"), c.getCadre()));
            }

            if (c.getGrade() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("grade"), c.getGrade()));
            }

            if (c.getEchelon() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("echelon"), c.getEchelon()));
            }

            return predicates;
        };
    }
}
