package com.example.sirh.modules.skills.specification;

import com.example.sirh.modules.skills.criteria.GroupeCompetenceCriteria;
import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import org.springframework.data.jpa.domain.Specification;

public class GroupeCompetenceSpecification {

    public static Specification<GroupeCompetenceEntity> build(GroupeCompetenceCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("name")), g),
                                cb.like(cb.lower(root.get("description")), g)
                        )
                );
            }

            if (c.getName() != null && !c.getName().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("name")),
                                "%" + c.getName().toLowerCase() + "%"));
            }

            if (c.getDescription() != null && !c.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")),
                                "%" + c.getDescription().toLowerCase() + "%"));
            }

            return predicates;
        };
    }
}