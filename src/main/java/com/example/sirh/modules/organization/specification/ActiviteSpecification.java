package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.ActiviteCriteria;
import com.example.sirh.modules.organization.entity.Activite;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;

public class ActiviteSpecification {

    public static Specification<Activite> withCriteria(ActiviteCriteria criteria) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();

            if (StringUtils.hasText(criteria.getGlobal())) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("designationObjet")), g),
                        cb.like(cb.lower(root.get("description")), g)
                ));
            }

            if (StringUtils.hasText(criteria.getDesignationObjet())) {
                predicates.add(
                        cb.like(cb.lower(root.get("designationObjet")),
                                "%" + criteria.getDesignationObjet().toLowerCase() + "%")
                );
            }

            if (StringUtils.hasText(criteria.getDescription())) {
                predicates.add(
                        cb.like(cb.lower(root.get("description")),
                                "%" + criteria.getDescription().toLowerCase() + "%")
                );
            }

            if (criteria.getPosteTravailId() != null) {
                predicates.add(
                        cb.equal(root.get("posteTravail").get("id"),
                                criteria.getPosteTravailId())
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
