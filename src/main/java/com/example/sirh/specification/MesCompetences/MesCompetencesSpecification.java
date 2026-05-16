package com.example.sirh.specification.MesCompetences;

import com.example.sirh.criteria.MesCompetences.MesCompetencesCriteria;
import com.example.sirh.entity.MesCompetences.MesCompetencesEntity;
import org.springframework.data.jpa.domain.Specification;

public class MesCompetencesSpecification {

    public static Specification<MesCompetencesEntity> build(MesCompetencesCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("competence")), g),
                        cb.like(cb.lower(root.get("type")), g)
                ));
            }

            if (c.getCompetence() != null && !c.getCompetence().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("competence")), "%" + c.getCompetence().toLowerCase() + "%"));
            }

            if (c.getType() != null && !c.getType().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("type"), c.getType()));
            }

            if (c.getNiveau() != null && !c.getNiveau().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("niveau"), c.getNiveau()));
            }

            if (c.getDateAcquisition() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateAcquisition"), c.getDateAcquisition()));
            }

            if (c.getDateDerniereMiseAJour() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDerniereMiseAJour"), c.getDateDerniereMiseAJour()));
            }

            return predicates;
        };
    }
}