package com.example.sirh.specification.DemandeAttestation;

import com.example.sirh.criteria.DemandeAttestation.DemandeAttestationCriteria;
import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
import org.springframework.data.jpa.domain.Specification;

public class DemandeAttestationSpecification {

    public static Specification<DemandeAttestationEntity> build(DemandeAttestationCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("matricule")), g),
                                cb.like(cb.lower(root.get("type")), g),
                                cb.like(cb.lower(root.get("numero")), g),
                                cb.like(cb.lower(root.get("statut")), g)
                        ));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getType() != null && !c.getType().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("type")),
                                "%" + c.getType().toLowerCase() + "%"));
            }

            if (c.getNumero() != null && !c.getNumero().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("numero")),
                                "%" + c.getNumero().toLowerCase() + "%"));
            }

            if (c.getStatut() != null && !c.getStatut().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("statut")),
                                "%" + c.getStatut().toLowerCase() + "%"));
            }

            if (c.getDateCreation() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateCreation"), c.getDateCreation()));
            }

            return predicates;
        };
    }
}
