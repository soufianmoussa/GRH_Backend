package com.example.sirh.modules.career.specification;


import com.example.sirh.modules.career.criteria.MouvementCriteria;
import com.example.sirh.modules.career.entity.Mouvement;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class MouvementSpecification {

    public static Specification<Mouvement> byCriteria(MouvementCriteria criteria) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Not cancelled
            predicates.add(cb.isFalse(root.get("annule")));

            if (criteria.getGlobal() != null && !criteria.getGlobal().isBlank()) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                Join<?, ?> agentJoin = root.join("agent", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(agentJoin.get("matricule")), g),
                        cb.like(cb.lower(root.get("acte")), g)
                ));
            }

            if (criteria.getMatricule() != null && !criteria.getMatricule().isBlank()) {
                predicates.add(cb.equal(root.get("agent").get("matricule"), criteria.getMatricule()));
            }

            if (criteria.getAgentId() != null) {
                predicates.add(cb.equal(root.get("agent").get("id"), criteria.getAgentId()));
            }

            if (criteria.getAgentIds() != null && !criteria.getAgentIds().isEmpty()) {
                predicates.add(root.get("agent").get("id").in(criteria.getAgentIds()));
            }

            if (criteria.getTypeActe() != null) {
                predicates.add(cb.equal(root.get("typeActe"), criteria.getTypeActe()));
            }

            if (criteria.getDateEffetFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("dateEffet"), criteria.getDateEffetFrom()));
            }

            if (criteria.getDateEffetTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("dateEffet"), criteria.getDateEffetTo()));
            }

            // ORDER BY agent.matricule, dateEffet
            Join<?, ?> orderAgent = root.join("agent", JoinType.LEFT);
            query.orderBy(
                    cb.asc(orderAgent.get("matricule")),
                    cb.asc(root.get("dateEffet"))
            );

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
