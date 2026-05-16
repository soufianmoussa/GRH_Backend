package com.example.sirh.modules.leave.repository;

import com.example.sirh.modules.leave.entity.HistoriqueSoldeCongeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoriqueSoldeCongeRepository extends JpaRepository<HistoriqueSoldeCongeEntity, Long> {

    List<HistoriqueSoldeCongeEntity> findByAgentIdOrderByDateOperationDesc(Long agentId);

    List<HistoriqueSoldeCongeEntity> findByAgentIdAndAnneeOrderByDateOperationDesc(Long agentId, Integer annee);

    HistoriqueSoldeCongeEntity findFirstByAgentIdAndAnneeOrderByDateOperationDesc(Long agentId, Integer annee);

    void deleteAllByAgentId(Long agentId);
}
