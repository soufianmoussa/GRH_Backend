package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.HistoriqueAffectationCriteria;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueAffectationSpecification {

    public static Specification<HistoriqueAffectationEntity> build(HistoriqueAffectationCriteria c) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (c == null) return cb.conjunction();

            if (c.getAgentId() != null) {
                predicates.add(cb.equal(root.get("agent").get("id"), c.getAgentId()));
            }

            if (hasText(c.getMatricule())) {
                predicates.add(cb.like(cb.lower(root.get("matricule")), like(c.getMatricule())));
            }

            if (c.getType() != null) {
                predicates.add(cb.equal(root.get("type"), c.getType()));
            }

            if (c.getStatut() != null) {
                predicates.add(cb.equal(root.get("statut"), c.getStatut()));
            }

            if (hasText(c.getPerformedBy())) {
                predicates.add(cb.like(cb.lower(root.get("performedBy")), like(c.getPerformedBy())));
            }

            if (c.getPosteId() != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("ancienPoste").get("id"), c.getPosteId()),
                        cb.equal(root.get("nouveauPoste").get("id"), c.getPosteId())
                ));
            }

            if (c.getUniteId() != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("ancienneUnite").get("id"), c.getUniteId()),
                        cb.equal(root.get("nouvelleUnite").get("id"), c.getUniteId())
                ));
            }

            if (c.getDateEffetFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateEffet"), c.getDateEffetFrom()));
            }
            if (c.getDateEffetTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateEffet"), c.getDateEffetTo()));
            }

            // legacy text filters (back-compat)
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
                        cb.like(cb.lower(cb.coalesce(root.get("agentNomSnapshot"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("agentPrenomSnapshot"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("performedBy"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("motif"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("ancienneImpBudg"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("ancienneLocalite"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("nouvelleImpBudg"), "")), g),
                        cb.like(cb.lower(cb.coalesce(root.get("nouvelleLocalite"), "")), g)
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
