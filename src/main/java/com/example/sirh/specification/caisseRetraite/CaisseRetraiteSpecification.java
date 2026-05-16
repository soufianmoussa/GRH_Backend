package com.example.sirh.specification.caisseRetraite;

import com.example.sirh.criteria.caisseRetraite.CaisseRetraiteCriteria;
import com.example.sirh.entity.caisseRetraite.CaisseRetraite;
import org.springframework.data.jpa.domain.Specification;

public class CaisseRetraiteSpecification {

    public static Specification<CaisseRetraite> build(CaisseRetraiteCriteria criteria) {

        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (criteria == null) return predicate;

            if (criteria.getGlobal() != null && !criteria.getGlobal().isBlank()) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g)
                ));
            }

            if (criteria.getMatricule() != null) {
                predicate = cb.and(predicate,
                        cb.like(root.get("matricule"), "%" + criteria.getMatricule() + "%"));
            }

            if (criteria.getCaisseCotisation() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("caisseCotisation"), criteria.getCaisseCotisation()));
            }

            return predicate;
        };
    }

}
