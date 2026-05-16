package com.example.sirh.repository.historiqueAffectation;

import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface HistoriqueAffectationRepository extends JpaRepository<HistoriqueAffectationEntity, Long>, JpaSpecificationExecutor<HistoriqueAffectationEntity> {

    boolean existsByMatriculeIgnoreCaseAndDateEffet(String matricule, java.time.LocalDate dateEffet);

    boolean existsByMatriculeIgnoreCaseAndDateEffetAndIdNot(String matricule, java.time.LocalDate dateEffet, Long id);
}