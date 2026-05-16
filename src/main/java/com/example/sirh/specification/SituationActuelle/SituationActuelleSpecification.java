package com.example.sirh.specification.SituationActuelle;

import com.example.sirh.criteria.SituationActuelle.SituationActuelleCriteria;
import com.example.sirh.entity.SituationActuelle.SituationActuelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class SituationActuelleSpecification {

    public static Specification<SituationActuelleEntity> build(SituationActuelleCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("structure")), g),
                        cb.like(cb.lower(root.get("fonction")), g),
                        cb.like(cb.lower(root.get("observation")), g)
                ));
            }

            if (c.getOrdre() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("ordre"), c.getOrdre()));
            }

            if (c.getStructure() != null && !c.getStructure().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("structure")), "%" + c.getStructure().toLowerCase() + "%"));
            }

            if (c.getFonction() != null && !c.getFonction().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("fonction")), "%" + c.getFonction().toLowerCase() + "%"));
            }

            if (c.getObservation() != null && !c.getObservation().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("observation")), "%" + c.getObservation().toLowerCase() + "%"));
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