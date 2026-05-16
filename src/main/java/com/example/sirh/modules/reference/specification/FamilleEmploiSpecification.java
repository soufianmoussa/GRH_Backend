package com.example.sirh.modules.reference.specification;

import com.example.sirh.modules.reference.criteria.FamilleEmploiCriteria;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import org.springframework.data.jpa.domain.Specification;

public class FamilleEmploiSpecification {

    private FamilleEmploiSpecification() {}

    public static Specification<FamilleEmploiEntity> build(FamilleEmploiCriteria criteria) {
        return (root, query, cb) -> {

            if (criteria == null) return cb.conjunction();

            var predicate = cb.conjunction();

            if (criteria.getGlobal() != null && !criteria.getGlobal().trim().isEmpty()) {
                String like = "%" + criteria.getGlobal().trim().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("famillesEmploi")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }

            return predicate;
        };
    }
}
