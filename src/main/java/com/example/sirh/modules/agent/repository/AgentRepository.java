package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long>,
        JpaSpecificationExecutor<Agent> {

    Optional<Agent> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);

    boolean existsByCin(String cin);

    @Query("""
            SELECT a FROM Agent a
            WHERE a.id NOT IN (
                SELECT aap.agent.id FROM AffectationAgentPosteEntity aap
                WHERE aap.statut = com.example.sirh.modules.organization.enums.StatutAffectation.ACTIVE
            )
            ORDER BY a.nom, a.prenom
            """)
    List<Agent> findAgentsWithoutActiveAffectation();

    @Query("""
            SELECT a FROM Agent a
            JOIN AffectationAgentPosteEntity aap ON aap.agent.id = a.id
            WHERE aap.poste.uniteStructurelle.id = :uniteId
            AND aap.statut = com.example.sirh.modules.organization.enums.StatutAffectation.ACTIVE
            ORDER BY a.nom, a.prenom
            """)
    List<Agent> findAgentsByUniteId(@org.springframework.data.repository.query.Param("uniteId") Long uniteId);
}
