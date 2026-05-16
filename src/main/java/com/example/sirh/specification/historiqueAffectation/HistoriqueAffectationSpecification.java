package com.example.sirh.specification.historiqueAffectation;

import com.example.sirh.criteria.historiqueAffectation.HistoriqueAffectationCriteria;
import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueAffectationSpecification {

    public static Specification<HistoriqueAffectationEntity> build(HistoriqueAffectationCriteria c) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (c == null) return cb.conjunction();

            if (hasText(c.getMatricule())) {
                predicates.add(cb.like(cb.lower(root.get("matricule")), like(c.getMatricule())));
            }

            if (c.getDateEffetFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateEffet"), c.getDateEffetFrom()));
            }
            if (c.getDateEffetTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateEffet"), c.getDateEffetTo()));
            }

            if (hasText(c.getAncienneImpBudg())) {
                predicates.add(cb.like(cb.lower(root.get("ancienneImpBudg")), like(c.getAncienneImpBudg())));
            }
            if (hasText(c.getAncienneLocalite())) {
                predicates.add(cb.like(cb.lower(root.get("ancienneLocalite")), like(c.getAncienneLocalite())));
            }
            if (hasText(c.getNouvelleImpBudg())) {
                predicates.add(cb.like(cb.lower(root.get("nouvelleImpBudg")), like(c.getNouvelleImpBudg())));
            }
            if (hasText(c.getNouvelleLocalite())) {
                predicates.add(cb.like(cb.lower(root.get("nouvelleLocalite")), like(c.getNouvelleLocalite())));
            }

            if (hasText(c.getGlobal())) {
                String g = like(c.getGlobal());
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("ancienneImpBudg")), g),
                        cb.like(cb.lower(root.get("ancienneLocalite")), g),
                        cb.like(cb.lower(root.get("nouvelleImpBudg")), g),
                        cb.like(cb.lower(root.get("nouvelleLocalite")), g)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String like(String s) {
        return "%" + s.trim().toLowerCase() + "%";
    }
}