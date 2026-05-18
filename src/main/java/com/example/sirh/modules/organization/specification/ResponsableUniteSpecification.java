package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.ResponsableUniteCriteria;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import org.springframework.data.jpa.domain.Specification;

public class ResponsableUniteSpecification {

    public static Specification<ResponsableUniteEntity> build(ResponsableUniteCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.join("agent").get("nom")), g),
                        cb.like(cb.lower(root.join("agent").get("prenom")), g),
                        cb.like(cb.lower(root.join("agent").get("matricule")), g),
                        cb.like(cb.lower(root.join("unite").get("libelle")), g)
                ));
            }

            if (c.getUniteId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("unite").get("id"), c.getUniteId()));
            }

            if (c.getAgentId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("agent").get("id"), c.getAgentId()));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            if (c.getTypeUnite() != null) {
                predicates = cb.and(predicates, cb.equal(root.join("unite").get("type"), c.getTypeUnite()));
            }

            return predicates;
        };
    }
}