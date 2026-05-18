package com.example.sirh.modules.diplomas.specification;

import com.example.sirh.modules.diplomas.criteria.DiplomeCriteria;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import org.springframework.data.jpa.domain.Specification;

public class DiplomeSpecification {

    public static Specification<DiplomeEntity> build(DiplomeCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;


            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.join("agent").get("matricule")), g),
                        cb.like(cb.lower(root.get("mention")), g),
                        cb.like(cb.lower(root.join("etablissement").join("typeEtab").get("libelle")), g),
                        cb.like(cb.lower(root.join("specialite").join("formationInitiale").get("libelle")), g),
                        cb.like(cb.lower(root.join("niveau").get("libelle")), g),
                        cb.like(cb.lower(root.join("etablissement").get("libelle")), g),
                        cb.like(cb.lower(root.join("specialite").get("libelle")), g)
                ));
            }

            if (c.getAllowedMatricules() != null && !c.getAllowedMatricules().isEmpty()) {
                predicates = cb.and(predicates, root.join("agent").get("matricule").in(c.getAllowedMatricules()));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.join("agent").get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getNiveau() != null && !c.getNiveau().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.join("niveau").get("code"), c.getNiveau()));
            }

            if (c.getSpecialite() != null && !c.getSpecialite().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.join("specialite").get("code"), c.getSpecialite()));
            }

            if (c.getEtablissement() != null && !c.getEtablissement().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.join("etablissement").get("code"), c.getEtablissement()));
            }

            if (c.getTypeEtab() != null && !c.getTypeEtab().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.join("etablissement").join("typeEtab").get("code"), c.getTypeEtab()));
            }

            if (c.getFormationInitiale() != null && !c.getFormationInitiale().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.join("specialite").join("formationInitiale").get("code"), c.getFormationInitiale()));
            }

            if (c.getCodePays() != null && !c.getCodePays().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("codePays"), c.getCodePays()));
            }

            if (c.getMention() != null && !c.getMention().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("mention")), "%" + c.getMention().toLowerCase() + "%"));
            }

            if (c.getDateObtention() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateObtention"), c.getDateObtention()));
            }

            return predicates;
        };
    }
}
