package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeModificationRepository extends JpaRepository<DemandeModification, Long> {

    List<DemandeModification> findByAgentIdOrderByDateCreationDesc(Long agentId);

    List<DemandeModification> findByStatutOrderByDateCreationAsc(StatutModification statut);

    List<DemandeModification> findAllByOrderByDateCreationDesc();

    boolean existsByAgentIdAndTypeAndStatut(Long agentId, TypeModification type, StatutModification statut);
}
