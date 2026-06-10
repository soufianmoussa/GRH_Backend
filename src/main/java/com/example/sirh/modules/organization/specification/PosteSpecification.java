package com.example.sirh.modules.organization.specification;

import com.example.sirh.modules.organization.criteria.PosteCriteria;
import com.example.sirh.modules.organization.entity.PosteEntity;
import org.springframework.data.jpa.domain.Specification;

public class PosteSpecification {

    public static Specification<PosteEntity> build(PosteCriteria c) {
        return (root, query, cb) -> {
            var p = cb.conjunction();

            // Exclure les postes archivés par défaut (sauf includeArchived=true).
            if (c == null || !Boolean.TRUE.equals(c.getIncludeArchived())) {
                p = cb.and(p, cb.isNull(root.get("dateArchive")));
            }

            if (c == null) return p;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                p = cb.and(p, cb.or(
                        cb.like(cb.lower(root.get("codeCourt")), g),
                        cb.like(cb.lower(root.get("libelleDuPoste")), g)
                ));
            }

            if (c.getCodeCourt() != null && !c.getCodeCourt().isBlank()) {
                p = cb.and(p, cb.like(cb.lower(root.get("codeCourt")),
                        "%" + c.getCodeCourt().toLowerCase() + "%"));
            }

            if (c.getLibelleDuPoste() != null && !c.getLibelleDuPoste().isBlank()) {
                p = cb.and(p, cb.like(cb.lower(root.get("libelleDuPoste")),
                        "%" + c.getLibelleDuPoste().toLowerCase() + "%"));
            }

            if (c.getUniteStructurelleId() != null) {
                p = cb.and(p, cb.equal(root.get("uniteStructurelle").get("id"), c.getUniteStructurelleId()));
            }

            if (c.getFonctionId() != null) {
                p = cb.and(p, cb.equal(root.get("fonction").get("id"), c.getFonctionId()));
            }

            if (c.getPosteTravailId() != null) {
                p = cb.and(p, cb.equal(root.get("posteTravail").get("id"), c.getPosteTravailId()));
            }

            return p;
        };
    }
}
