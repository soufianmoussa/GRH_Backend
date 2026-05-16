package com.example.sirh.specification.distinctionsHonorifiques;

import com.example.sirh.criteria.distinctionsHonorifiques.DistinctionHonorifiqueCriteria;
import com.example.sirh.entity.distinctionsHonorifiques.DistinctionHonorifique;
import org.springframework.data.jpa.domain.Specification;

public class DistinctionHonorifiqueSpecification {

    public static Specification<DistinctionHonorifique> build(
            DistinctionHonorifiqueCriteria criteria) {

        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if(criteria == null) return predicates;


            if (criteria.getGlobal() != null && !criteria.getGlobal().isBlank()) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("distinction")), g)
                ));
            }

            if (criteria.getMatricule() != null) {
                predicates = cb.and(predicates,
                        cb.like(root.get("matricule"),
                                "%" + criteria.getMatricule() + "%"));
            }

            if (criteria.getDistinction() != null) {
                predicates = cb.and(predicates,
                        cb.like(root.get("distinction"),
                                "%" + criteria.getDistinction() + "%"));
            }

            return predicates;
        };
    }
}