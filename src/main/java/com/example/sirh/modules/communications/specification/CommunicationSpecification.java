package com.example.sirh.modules.communications.specification;

import com.example.sirh.modules.communications.criteria.CommunicationCriteria;
import com.example.sirh.modules.communications.entity.CommunicationEntity;
import org.springframework.data.jpa.domain.Specification;

public class CommunicationSpecification {

    public static Specification<CommunicationEntity> build(CommunicationCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("email")), g),
                        cb.like(cb.lower(root.get("telephoneDomicile")), g),
                        cb.like(cb.lower(root.get("fax")), g),
                        cb.like(cb.lower(root.get("gsm")), g)
                ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")), "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("email")), "%" + c.getEmail().toLowerCase() + "%"));
            }

            if (c.getTelephoneDomicile() != null && !c.getTelephoneDomicile().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("telephoneDomicile")),
                                "%" + c.getTelephoneDomicile().toLowerCase() + "%"));
            }

            if (c.getFax() != null && !c.getFax().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("fax")), "%" + c.getFax().toLowerCase() + "%"));
            }

            if (c.getGsm() != null && !c.getGsm().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("gsm")), "%" + c.getGsm().toLowerCase() + "%"));
            }

            if (c.getDateRecrutement() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateRecrutement"), c.getDateRecrutement()));
            }

            return predicates;
        };
    }
}
