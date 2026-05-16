package com.example.sirh.modules.reference.specification;

import com.example.sirh.modules.reference.criteria.FamilleProfessionnelleCriteria;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class FamilleProfessionnelleSpecification {

    private FamilleProfessionnelleSpecification() {}

    public static Specification<FamilleProfessionnelleEntity> build(FamilleProfessionnelleCriteria criteria) {
        return (root, query, cb) -> {

            if (criteria == null) return cb.conjunction();

            var predicate = cb.conjunction();

            if (criteria.getGlobal() != null && !criteria.getGlobal().trim().isEmpty()) {
                String like = "%" + criteria.getGlobal().trim().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("famille")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }

            return predicate;
        };
    }
}
