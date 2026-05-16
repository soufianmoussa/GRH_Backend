package com.example.sirh.specification.referentielDesCompetences;


import com.example.sirh.criteria.referentielDesCompetences.CompetenceCriteria;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import org.springframework.data.jpa.domain.Specification;

public class CompetenceSpecification {

    public static Specification<CompetenceEntity> build(CompetenceCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;


            var groupeJoin = root.join("groupe");

            // ✅ global search
            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("competence")), g),
                        cb.like(cb.lower(root.get("description")), g),
                        cb.like(cb.lower(groupeJoin.get("name")), g)
                ));
            }

            if (c.getCompetence() != null && !c.getCompetence().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("competence")),
                                "%" + c.getCompetence().toLowerCase() + "%"));
            }

            if (c.getDescription() != null && !c.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")),
                                "%" + c.getDescription().toLowerCase() + "%"));
            }

            if (c.getGroupeId() != null) {
                predicates = cb.and(predicates,
                        cb.equal(groupeJoin.get("id"), c.getGroupeId()));
            }

            return predicates;
        };
    }
}
