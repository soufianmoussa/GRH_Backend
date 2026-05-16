package com.example.sirh.specification.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.SousFamilleCriteria;
import com.example.sirh.entity.famille_professionnelle.SousFamilleEntity;
import org.springframework.data.jpa.domain.Specification;

public class SousFamilleSpecification {

    private SousFamilleSpecification() {}

    public static Specification<SousFamilleEntity> build(SousFamilleCriteria criteria) {
        return (root, query, cb) -> {

            if (criteria == null) return cb.conjunction();

            var predicate = cb.conjunction();

            if (criteria.getFamilleProfessionnelleId() != null) {
                predicate = cb.and(predicate,
                        cb.equal(root.get("familleProfessionnelle").get("id"), criteria.getFamilleProfessionnelleId())
                );
            }

            if (criteria.getGlobal() != null && !criteria.getGlobal().trim().isEmpty()) {
                String like = "%" + criteria.getGlobal().trim().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("sousFamille")), like),
                        cb.like(cb.lower(root.get("description")), like),
                        cb.like(cb.lower(root.get("familleProfessionnelle").get("famille")), like)
                ));
            }

            return predicate;
        };
    }
}
