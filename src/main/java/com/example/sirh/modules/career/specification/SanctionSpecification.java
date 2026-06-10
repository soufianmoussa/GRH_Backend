package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.SanctionCriteria;
import com.example.sirh.modules.career.entity.Sanction;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class SanctionSpecification {

    public static Specification<Sanction> byCriteria(SanctionCriteria criteria) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (criteria.getGlobal() != null && !criteria.getGlobal().isBlank()) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                Join<?, ?> agentJoin = root.join("agent", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(agentJoin.get("matricule")), g),
                        cb.like(cb.lower(root.get("numeroDecision")), g),
                        cb.like(cb.lower(root.get("motif")), g)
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

            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }

            if (criteria.getDateEffetFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateEffet"), criteria.getDateEffetFrom()));
            }

            if (criteria.getDateEffetTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateEffet"), criteria.getDateEffetTo()));
            }

            // Les plus récents d'abord.
            query.orderBy(cb.desc(root.get("dateEffet")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
