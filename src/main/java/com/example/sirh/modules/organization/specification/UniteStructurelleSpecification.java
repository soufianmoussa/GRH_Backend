package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.UniteStructurelleCriteria;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class UniteStructurelleSpecification {

    public static Specification<UniteStructurelleEntity> build(UniteStructurelleCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            // Exclure les unités archivées par défaut (sauf includeArchived=true).
            if (c == null || !Boolean.TRUE.equals(c.getIncludeArchived())) {
                predicates = cb.and(predicates, cb.isNull(root.get("dateArchive")));
            }

            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("code")), g),
                        cb.like(cb.lower(root.get("abreviation")), g),
                        cb.like(cb.lower(root.get("libelle")), g)
                ));
            }

            if (c.getCode() != null && !c.getCode().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("code")), "%" + c.getCode().toLowerCase() + "%"));
            }

            if (c.getAbreviation() != null && !c.getAbreviation().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("abreviation")), "%" + c.getAbreviation().toLowerCase() + "%"));
            }

            if (c.getLibelle() != null && !c.getLibelle().isBlank()) {
                predicates = cb.and(predicates, cb.like(cb.lower(root.get("libelle")), "%" + c.getLibelle().toLowerCase() + "%"));
            }

            if (c.getType() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("type"), c.getType()));
            }

            if (c.getParentId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("parent").get("id"), c.getParentId()));
            }

            return predicates;
        };
    }
}