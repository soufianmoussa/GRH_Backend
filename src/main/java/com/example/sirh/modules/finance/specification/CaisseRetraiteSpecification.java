package com.example.sirh.modules.finance.specification;

import com.example.sirh.modules.finance.criteria.CaisseRetraiteCriteria;
import com.example.sirh.modules.finance.entity.CaisseRetraite;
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
