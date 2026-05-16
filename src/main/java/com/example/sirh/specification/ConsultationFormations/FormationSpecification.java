package com.example.sirh.specification.ConsultationFormations;

import com.example.sirh.criteria.ConsultationFormations.FormationCriteria;
import com.example.sirh.entity.ConsultationFormations.FormationEntity;
import org.springframework.data.jpa.domain.Specification;

public class FormationSpecification {

    public static Specification<FormationEntity> build(FormationCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("intituleStage")), g),
                        cb.like(cb.lower(root.get("intituleFormation")), g),
                        cb.like(cb.lower(root.get("agent").get("matricule")), g)
                ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("agent").get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getIntituleStage() != null && !c.getIntituleStage().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("intituleStage")), "%" + c.getIntituleStage().toLowerCase() + "%"));
            }

            if (c.getIntituleFormation() != null && !c.getIntituleFormation().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("intituleFormation")), "%" + c.getIntituleFormation().toLowerCase() + "%"));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.lessThanOrEqualTo(root.get("dateFin"), c.getDateFin()));
            }

            return predicates;
        };
    }
}
