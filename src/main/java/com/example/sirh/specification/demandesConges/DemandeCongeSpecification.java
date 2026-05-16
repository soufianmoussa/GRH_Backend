package com.example.sirh.specification.demandesConges;

import com.example.sirh.criteria.demandesConges.DemandeCongeCriteria;
import com.example.sirh.entity.demandesConges.DemandeCongeEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

public class DemandeCongeSpecification {

    /**
     * Restricts results to a fixed set of agent IDs (role-based scope).
     * <p>
     * Contract for the {@code allowedAgentIds} parameter:
     * <ul>
     *   <li>{@code null}    → no restriction (ADMIN scope, sees everything)</li>
     *   <li>non-empty set   → adds {@code agent_id IN (...)} to the SQL query</li>
     *   <li>empty set       → returns the always-false predicate {@code 1=0},
     *       so a misconfigured caller never accidentally leaks rows</li>
     * </ul>
     * Filtering happens at the database level so {@code Page#getTotalElements()}
     * stays accurate and the query remains pageable on large datasets.
     */
    public static Specification<DemandeCongeEntity> withScope(Set<Long> allowedAgentIds) {
        return (root, query, cb) -> {
            if (allowedAgentIds == null) {
                return cb.conjunction();
            }
            if (allowedAgentIds.isEmpty()) {
                return cb.disjunction();
            }
            return root.get("agent").get("id").in(allowedAgentIds);
        };
    }

    public static Specification<DemandeCongeEntity> build(DemandeCongeCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("agent").get("matricule")), g),
                                cb.like(cb.lower(root.get("agent").get("nom")), g),
                                cb.like(cb.lower(root.get("agent").get("prenom")), g),
                                cb.like(cb.lower(root.get("type").as(String.class)), g),
                                cb.like(cb.lower(root.get("statut").as(String.class)), g)
                        ));
            }

            if (c.getAgentId() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("agent").get("id"), c.getAgentId()));
            }

            if (c.getType() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("type"), c.getType()));
            }

            if (c.getStatut() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("statut"), c.getStatut()));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            if (c.getDateCreation() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateCreation"), c.getDateCreation()));
            }

            return predicates;
        };
    }
}
