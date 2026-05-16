package com.example.sirh.specification.gestionDesAbsences;

import com.example.sirh.criteria.gestionDesAbsences.CongeAbsenceCriteria;
import com.example.sirh.entity.gestionDesAbsences.CongeAbsence;
import org.springframework.data.jpa.domain.Specification;

public class CongeAbsenceSpecification {

    public static Specification<CongeAbsence> build(CongeAbsenceCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            // Global search => matricule OR categorieAbsence
            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("categorieAbsence")), g)
                ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getCategorieAbsence() != null && !c.getCategorieAbsence().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("categorieAbsence")),
                                "%" + c.getCategorieAbsence().toLowerCase() + "%"));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            return predicates;
        };
    }
}
