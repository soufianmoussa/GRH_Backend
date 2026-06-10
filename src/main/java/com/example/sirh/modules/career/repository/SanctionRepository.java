package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.Sanction;
import com.example.sirh.modules.career.enums.ActStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface SanctionRepository
        extends JpaRepository<Sanction, Long>, JpaSpecificationExecutor<Sanction> {

    /** Numérotation par préfixe « SA/<année>/ » pour générer le numéro de décision. */
    long countByNumeroDecisionStartingWith(String prefix);

    /** Anti-conflit : une seule sanction « en cours » à la fois pour un agent. */
    boolean existsByAgentIdAndStatusIn(Long agentId, Collection<ActStatus> statuses);
}
