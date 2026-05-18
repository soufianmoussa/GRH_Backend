package com.example.sirh.modules.payroll.specification;

import com.example.sirh.modules.payroll.entity.IndemniteComplementaire;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class IndemniteComplementaireSpecification {

    private IndemniteComplementaireSpecification() {}

    public static Specification<IndemniteComplementaire> hasAgentId(Long agentId) {
        return (root, query, cb) -> (agentId == null) ? null :
                cb.equal(root.get("agent").get("id"), agentId);
    }

    public static Specification<IndemniteComplementaire> hasRubrique(String rubrique) {
        return (root, query, cb) -> (rubrique == null || rubrique.isBlank()) ? null :
                cb.like(cb.lower(root.get("rubrique")), "%" + rubrique.toLowerCase().trim() + "%");
    }

    public static Specification<IndemniteComplementaire> inDateRange(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null || end == null) return null;
            return cb.and(
                    cb.lessThanOrEqualTo(root.get("dateOrigine"), end),
                    cb.greaterThanOrEqualTo(root.get("dateOrigine"), start)
            );
        };
    }
}
