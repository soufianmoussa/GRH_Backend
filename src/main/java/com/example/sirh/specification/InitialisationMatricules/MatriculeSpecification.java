package com.example.sirh.specification.InitialisationMatricules;

import com.example.sirh.criteria.InitialisationMatricules.MatriculeCriteria;
import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import org.springframework.data.jpa.domain.Specification;

public class MatriculeSpecification {

    public static Specification<MatriculeEntity> build(MatriculeCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (c == null) return predicates;


            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("domaine")), g),
                        cb.like(cb.lower(root.get("categorie")), g)
                ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getDomaine() != null && !c.getDomaine().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("domaine"), c.getDomaine()));
            }

            if (c.getSousDomaine() != null && !c.getSousDomaine().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("sousDomaine"), c.getSousDomaine()));
            }

            if (c.getCategorie() != null && !c.getCategorie().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("categorie"), c.getCategorie()));
            }

            if (c.getStatut() != null && !c.getStatut().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("statut"), c.getStatut()));
            }

            if (c.getTypeContrat() != null && !c.getTypeContrat().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("typeContrat"), c.getTypeContrat()));
            }

            if (c.getDateRecrutement() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateRecrutement"), c.getDateRecrutement()));
            }

            if (c.getSituation() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("situation"), c.getSituation()));
            }

            return predicates;
        };
    }
}
