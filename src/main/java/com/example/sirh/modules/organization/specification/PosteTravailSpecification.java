package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.PosteTravailCriteria;
import com.example.sirh.modules.organization.entity.PosteTravail;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class PosteTravailSpecification {

    public static Specification<PosteTravail> withCriteria(PosteTravailCriteria criteria) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Global search across text fields
            if (StringUtils.hasText(criteria.getGlobal())) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("designationObjet")), g),
                        cb.like(cb.lower(root.get("description")), g)
                ));
            }

            // Designation
            if (StringUtils.hasText(criteria.getDesignationObjet())) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("designationObjet")),
                                "%" + criteria.getDesignationObjet().toLowerCase() + "%"
                        )
                );
            }

            // Description
            if (StringUtils.hasText(criteria.getDescription())) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("description")),
                                "%" + criteria.getDescription().toLowerCase() + "%"
                        )
                );
            }

            // Famille professionnelle (FK-based)
            if (criteria.getFamilleProfessionnelleId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("familleProfessionnelleEntity").get("id"),
                                criteria.getFamilleProfessionnelleId()
                        )
                );
            }

            // Famille d'emploi (FK-based)
            if (criteria.getFamilleEmploiId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("familleEmploiEntity").get("id"),
                                criteria.getFamilleEmploiId()
                        )
                );
            }

            // Emploi (FK-based)
            if (criteria.getEmploiId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("emploiEntity").get("id"),
                                criteria.getEmploiId()
                        )
                );
            }

            // Activite
            if (criteria.getActiviteId() != null) {
                var join = root.join("activites", JoinType.LEFT);
                predicates.add(cb.equal(join.get("id"), criteria.getActiviteId()));
                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
