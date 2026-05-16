package com.example.sirh.modules.leave.specification;


import com.example.sirh.modules.leave.criteria.AccidentMaladieCriteria;
import com.example.sirh.modules.leave.entity.AccidentMaladie;
import org.springframework.data.jpa.domain.Specification;

public class AccidentMaladieSpecification {

    public static Specification<AccidentMaladie> build(AccidentMaladieCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("matricule")), g),
                                cb.like(cb.lower(root.get("categorieMaladie")), g),
                                cb.like(cb.lower(root.get("caracteristiqueArret")), g)
                        ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getCategorieMaladie() != null && !c.getCategorieMaladie().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("categorieMaladie")),
                                "%" + c.getCategorieMaladie().toLowerCase() + "%"));
            }

            return predicates;
        };
    }
}
