package com.example.sirh.modules.reference.specification;

import com.example.sirh.modules.reference.criteria.EmploiCriteria;
import com.example.sirh.modules.reference.entity.EmploiEntity;
import org.springframework.data.jpa.domain.Specification;

public class EmploiSpecification {

    private EmploiSpecification() {}

    public static Specification<EmploiEntity> build(EmploiCriteria criteria) {
        return (root, query, cb) -> {

            if (criteria == null) return cb.conjunction();

            var predicate = cb.conjunction();

            if (criteria.getFamilleEmploiId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("familleEmploi").get("id"), criteria.getFamilleEmploiId())
                );
            }

            if (criteria.getGlobal() != null && !criteria.getGlobal().trim().isEmpty()) {
                String like = "%" + criteria.getGlobal().trim().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("emploi")), like),
                        cb.like(cb.lower(root.get("description")), like),
                        cb.like(cb.lower(root.get("familleEmploi").get("famillesEmploi")), like)
                ));
            }

            return predicate;
        };
    }
}
