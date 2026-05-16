package com.example.sirh.specification.avancement;



import com.example.sirh.criteria.avancement.AvancementCriteria;
import com.example.sirh.entity.avancement.AvancementEntity;
import org.springframework.data.jpa.domain.Specification;

public class AvancementSpecification {

    public static Specification<AvancementEntity> build(AvancementCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getEchelle() != null && !c.getEchelle().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("echelle")),
                                "%" + c.getEchelle().toLowerCase() + "%"));
            }

            if (c.getEchelon() != null && !c.getEchelon().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("echelon")),
                                "%" + c.getEchelon().toLowerCase() + "%"));
            }

            if (c.getMotif() != null && !c.getMotif().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("motif")),
                                "%" + c.getMotif().toLowerCase() + "%"));
            }

            if (c.getDateEffet() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("dateEffet"), c.getDateEffet()));
            }

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("echelle")), g),
                        cb.like(cb.lower(root.get("echelon")), g),
                        cb.like(cb.lower(root.get("motif")), g)
                ));
            }


            return predicates;
        };
    }
}