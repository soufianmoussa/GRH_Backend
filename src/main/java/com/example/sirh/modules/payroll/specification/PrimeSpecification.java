package com.example.sirh.modules.payroll.specification;

import com.example.sirh.modules.payroll.criteria.PrimeCriteria;
import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import org.springframework.data.jpa.domain.Specification;

public class PrimeSpecification {

    public static Specification<PrimeExtraBudgEntity> build(PrimeCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.join("agent").get("matricule")), g)
                );
            }


            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.join("agent").get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getCodeCentre() != null && !c.getCodeCentre().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("codeCentre"), c.getCodeCentre()));
            }

            if (c.getTemoinGeneral() != null && !c.getTemoinGeneral().isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("temoinGeneral"), c.getTemoinGeneral()));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            return predicates;
        };
    }
}
