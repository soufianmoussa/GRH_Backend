package com.example.sirh.modules.agent.specification;


import com.example.sirh.modules.agent.criteria.AgentCriteria;
import com.example.sirh.modules.agent.entity.Agent;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class AgentSpecification {

    public static Specification<Agent> withCriteria(AgentCriteria criteria) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(criteria.getGlobal())) {
                String g = "%" + criteria.getGlobal().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("matricule")), g),
                        cb.like(cb.lower(root.get("nom")), g),
                        cb.like(cb.lower(root.get("prenom")), g),
                        cb.like(cb.lower(root.get("cin")), g)
                ));
            }

            if (StringUtils.hasText(criteria.getMatricule())) {
                predicates.add(
                        cb.like(cb.lower(root.get("matricule")),
                                "%" + criteria.getMatricule().toLowerCase() + "%")
                );
            }

            if (StringUtils.hasText(criteria.getNom())) {
                predicates.add(
                        cb.like(cb.lower(root.get("nom")),
                                "%" + criteria.getNom().toLowerCase() + "%")
                );
            }

            if (StringUtils.hasText(criteria.getPrenom())) {
                predicates.add(
                        cb.like(cb.lower(root.get("prenom")),
                                "%" + criteria.getPrenom().toLowerCase() + "%")
                );
            }

            if (StringUtils.hasText(criteria.getCin())) {
                predicates.add(cb.equal(root.get("cin"), criteria.getCin()));
            }

            if (StringUtils.hasText(criteria.getSexe())) {
                predicates.add(cb.equal(root.get("sexe"), criteria.getSexe()));
            }

            if (StringUtils.hasText(criteria.getVille())) {
                predicates.add(cb.equal(root.get("ville"), criteria.getVille()));
            }


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}