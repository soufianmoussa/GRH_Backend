package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.AffectationAgentPosteCriteria;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import org.springframework.data.jpa.domain.Specification;

public class AffectationAgentPosteSpecification {

    public static Specification<AffectationAgentPosteEntity> build(AffectationAgentPosteCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                var pattern = "%" + c.getGlobal().toLowerCase() + "%";
                var agent = root.join("agent");
                var poste = root.join("poste");

                var globalPredicate = cb.or(
                        cb.like(cb.lower(agent.get("nom")), pattern),
                        cb.like(cb.lower(agent.get("prenom")), pattern),
                        cb.like(cb.lower(agent.get("matricule")), pattern),
                        cb.like(cb.lower(poste.get("libelleDuPoste")), pattern),
                        cb.like(cb.lower(poste.get("codeCourt")), pattern)
                );
                predicates = cb.and(predicates, globalPredicate);
            }

            if (c.getAgentNom() != null && !c.getAgentNom().isBlank()) {
                var agent = root.join("agent");
                predicates = cb.and(predicates,
                        cb.like(cb.lower(agent.get("nom")), "%" + c.getAgentNom().toLowerCase() + "%"));
            }

            if (c.getAgentMatricule() != null && !c.getAgentMatricule().isBlank()) {
                var agent = root.join("agent");
                predicates = cb.and(predicates,
                        cb.like(cb.lower(agent.get("matricule")), "%" + c.getAgentMatricule().toLowerCase() + "%"));
            }

            if (c.getPosteLibelle() != null && !c.getPosteLibelle().isBlank()) {
                var poste = root.join("poste");
                predicates = cb.and(predicates,
                        cb.like(cb.lower(poste.get("libelleDuPoste")), "%" + c.getPosteLibelle().toLowerCase() + "%"));
            }

            if (c.getStatut() != null && !c.getStatut().isBlank()) {
                try {
                    var statutEnum = StatutAffectation.valueOf(c.getStatut().toUpperCase());
                    predicates = cb.and(predicates, cb.equal(root.get("statut"), statutEnum));
                } catch (IllegalArgumentException ignored) {
                    // Invalid statut value — ignore filter
                }
            }

            if (c.getDateDebutFrom() != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("dateDebut"), c.getDateDebutFrom()));
            }

            if (c.getDateDebutTo() != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("dateDebut"), c.getDateDebutTo()));
            }

            return predicates;
        };
    }
}
