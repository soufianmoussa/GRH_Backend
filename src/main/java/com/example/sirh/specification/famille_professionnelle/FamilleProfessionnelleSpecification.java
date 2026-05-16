package com.example.sirh.specification.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.FamilleProfessionnelleCriteria;
import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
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
