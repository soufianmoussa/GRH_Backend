package com.example.sirh.modules.finance.specification;


import com.example.sirh.modules.finance.criteria.PretFinancierCriteria;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import org.springframework.data.jpa.domain.Specification;

public class PretFinancierSpecification {

    public static Specification<PretFinancierEntity> build(PretFinancierCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;


            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("typePret")), g),
                        cb.like(cb.lower(root.get("conditions")), g),
                        cb.like(cb.lower(root.get("numeroDossier")), g)
                );
            }


            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getTypePret() != null && !c.getTypePret().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("typePret")),
                                "%" + c.getTypePret().toLowerCase() + "%"));
            }

            if (c.getConditions() != null && !c.getConditions().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("conditions")),
                                "%" + c.getConditions().toLowerCase() + "%"));
            }

            if (c.getNumeroDossier() != null && !c.getNumeroDossier().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("numeroDossier")),
                                "%" + c.getNumeroDossier().toLowerCase() + "%"));
            }

            if (c.getDateOctroi() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateOctroi"), c.getDateOctroi()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            return predicates;
        };
    }
}
