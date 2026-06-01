package com.example.sirh.modules.career.specification;


import com.example.sirh.modules.career.criteria.EchelleCriteria;
import com.example.sirh.modules.career.entity.EchelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class EchelleSpecification {

    public static Specification<EchelleEntity> build(EchelleCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if(c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("echelle")), g),
                        cb.like(cb.lower(root.get("description")), g),
                        cb.like(cb.lower(root.get("niveauDiplome")), g)
                ));
            }

            if (c.getEchelle() != null && !c.getEchelle().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("echelle")),
                                "%" + c.getEchelle().toLowerCase() + "%"));
            }

            if (c.getDescription() != null && !c.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")),
                                "%" + c.getDescription().toLowerCase() + "%"));
            }

            if (c.getNiveauDiplome() != null && !c.getNiveauDiplome().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("niveauDiplome")),
                                "%" + c.getNiveauDiplome().toLowerCase() + "%"));
            }

            return predicates;

        };
    }
}
