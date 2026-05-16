package com.example.sirh.modules.payroll.specification;

import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class IndemnitePermanenteSpecification {

    private IndemnitePermanenteSpecification() {}

    public static Specification<IndemnitePermanente> hasAgentId(Long agentId) {
        return (root, query, cb) -> (agentId == null) ? null :
                cb.equal(root.get("agent").get("id"), agentId);
    }

    public static Specification<IndemnitePermanente> hasRubrique(String rubrique) {
        return (root, query, cb) -> (rubrique == null || rubrique.isBlank()) ? null :
                cb.like(cb.lower(root.get("rubrique")), "%" + rubrique.toLowerCase().trim() + "%");
    }

    // Overlap between given search period and attribution period
    public static Specification<IndemnitePermanente> overlapsPeriod(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null || end == null) return null;
            return cb.and(
                    cb.lessThanOrEqualTo(root.get("dateDebutAttribution"), end),
                    cb.greaterThanOrEqualTo(root.get("dateFinAttribution"), start)
            );
        };
    }
}
