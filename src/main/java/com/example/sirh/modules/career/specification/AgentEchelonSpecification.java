package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.AgentEchelonCriteria;
import com.example.sirh.modules.career.entity.AgentEchelonEntity;
import org.springframework.data.jpa.domain.Specification;

public class AgentEchelonSpecification {

    public static Specification<AgentEchelonEntity> build(AgentEchelonCriteria c) {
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
                        cb.equal(cb.lower(root.get("matricule")), c.getMatricule().toLowerCase()));
            }

            if (c.getEchelonId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("echelon").get("id"), c.getEchelonId()));
            }

            return predicates;
        };
    }
}
