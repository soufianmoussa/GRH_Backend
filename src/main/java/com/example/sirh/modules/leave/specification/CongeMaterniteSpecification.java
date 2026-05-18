package com.example.sirh.modules.leave.specification;

import com.example.sirh.modules.leave.criteria.CongeMaterniteCriteria;
import com.example.sirh.modules.leave.entity.CongeMaternite;
import org.springframework.data.jpa.domain.Specification;

public class CongeMaterniteSpecification {

    public static Specification<CongeMaternite> build(CongeMaterniteCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("agent").get("matricule")), g));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("agent").get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getCategorieNaissance() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("categorieNaissance"), c.getCategorieNaissance()));
            }

            if (c.getDateDebutFrom() != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("dateDebut"), c.getDateDebutFrom()));
            }

            if (c.getDateDebutTo() != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("dateDebut"), c.getDateDebutTo()));
            }

            if (c.getDateFinFrom() != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("dateFin"), c.getDateFinFrom()));
            }

            if (c.getDateFinTo() != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("dateFin"), c.getDateFinTo()));
            }

            return predicates;
        };
    }
}

