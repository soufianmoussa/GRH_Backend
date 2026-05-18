package com.example.sirh.modules.career.specification;

import com.example.sirh.modules.career.criteria.NoteAnnuelleCriteria;
import com.example.sirh.modules.career.entity.NoteAnnuelleEntity;
import org.springframework.data.jpa.domain.Specification;

public class NoteAnnuelleSpecification {

    public static Specification<NoteAnnuelleEntity> build(NoteAnnuelleCriteria c) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (c == null) return predicates;

            if (c.getGlobal() != null && !c.getGlobal().isBlank()) {
                String g = "%" + c.getGlobal().toLowerCase() + "%";
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")), g));
            }

            if (c.getMatricule() != null && !c.getMatricule().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + c.getMatricule().toLowerCase() + "%"));
            }

            if (c.getDateDebut() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateDebut"), c.getDateDebut()));
            }

            if (c.getDateFin() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("dateFin"), c.getDateFin()));
            }

            if (c.getNoteCP() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("noteCP"), c.getNoteCP()));
            }

            if (c.getNoteEP() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("noteEP"), c.getNoteEP()));
            }

            if (c.getNoteComport() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("noteComport"), c.getNoteComport()));
            }

            return predicates;
        };
    }
}
