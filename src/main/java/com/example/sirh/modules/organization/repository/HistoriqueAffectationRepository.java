package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface HistoriqueAffectationRepository extends JpaRepository<HistoriqueAffectationEntity, Long>, JpaSpecificationExecutor<HistoriqueAffectationEntity> {

    boolean existsByMatriculeIgnoreCaseAndDateEffet(String matricule, java.time.LocalDate dateEffet);

    boolean existsByMatriculeIgnoreCaseAndDateEffetAndIdNot(String matricule, java.time.LocalDate dateEffet, Long id);

    List<HistoriqueAffectationEntity> findByAgentIdOrderByDateEffetDescIdDesc(Long agentId);
}
