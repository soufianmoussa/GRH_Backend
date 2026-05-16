package com.example.sirh.specification.ServiceAnterieur;


import com.example.sirh.criteria.ServiceAnterieur.ServiceAnterieurCriteria;
import com.example.sirh.entity.ServiceAnterieur.ServiceAnterieurEntity;
import org.springframework.data.jpa.domain.Specification;

public class ServiceAnterieurSpecification {

    public static Specification<ServiceAnterieurEntity> build(ServiceAnterieurCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getLocalite() != null && !c.getLocalite().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("localite")),
                                "%" + c.getLocalite().toLowerCase() + "%"));
            }

            if (c.getCodePays() != null && !c.getCodePays().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("codePays")),
                                "%" + c.getCodePays().toLowerCase() + "%"));
            }

            if (c.getActivite() != null && !c.getActivite().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("activite")),
                                "%" + c.getActivite().toLowerCase() + "%"));
            }

            if (c.getTypeContrat() != null && !c.getTypeContrat().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("typeContrat")),
                                "%" + c.getTypeContrat().toLowerCase() + "%"));
            }

            if (c.getServiceValidable() != null && !c.getServiceValidable().isBlank()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("serviceValidable"), c.getServiceValidable()));
            }

            if (c.getGrade() != null && !c.getGrade().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("grade")),
                                "%" + c.getGrade().toLowerCase() + "%"));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getFinValidite() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("finValidite"), c.getFinValidite()));
            }

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("localite")), g),
                        cb.like(cb.lower(root.get("codePays")), g),
                        cb.like(cb.lower(root.get("activite")), g),
                        cb.like(cb.lower(root.get("typeContrat")), g),
                        cb.like(cb.lower(root.get("grade")), g)
                );
            }

            return predicates;
        };
    }
}
