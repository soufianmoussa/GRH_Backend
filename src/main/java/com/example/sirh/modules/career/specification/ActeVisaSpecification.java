package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.ActeVisaCriteria;
import com.example.sirh.modules.career.entity.ActeVisaEntity;
import org.springframework.data.jpa.domain.Specification;

public class ActeVisaSpecification {

    public static Specification<ActeVisaEntity> build(ActeVisaCriteria c) {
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
                        cb.like(cb.lower(root.get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getActe() != null && !c.getActe().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("acte"), c.getActe()));
            }

            if (c.getTypeActe() != null && !c.getTypeActe().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("typeActe"), c.getTypeActe()));
            }

            if (c.getImputation() != null && !c.getImputation().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("imputation"), c.getImputation()));
            }

            if (c.getAnneeVisa() != null && !c.getAnneeVisa().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("anneeVisa"), c.getAnneeVisa()));
            }

            if (c.getNumeroVisa() != null && !c.getNumeroVisa().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("numeroVisa"), c.getNumeroVisa()));
            }

            if (c.getDateEffet() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateEffet"), c.getDateEffet()));
            }

            if (c.getDateEnvoiCED() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateEnvoiCED"), c.getDateEnvoiCED()));
            }

            return predicates;
        };
    }
}
