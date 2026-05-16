package com.example.sirh.repository.demandeModification;

import com.example.sirh.entity.demandeModification.DemandeModification;
import com.example.sirh.enums.StatutModification;
import com.example.sirh.enums.TypeModification;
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
