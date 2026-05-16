package com.example.sirh.specification.FamilleEtEmploi;

import com.example.sirh.criteria.FamilleEtEmploi.FamilleEmploiCriteria;
import com.example.sirh.entity.FamilleEtEmploi.FamilleEmploiEntity;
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
