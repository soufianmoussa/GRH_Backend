package com.example.sirh.modules.reference.repository;

import com.example.sirh.modules.reference.entity.SousFamilleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SousFamilleRepository extends JpaRepository<SousFamilleEntity, Long>,
        JpaSpecificationExecutor<SousFamilleEntity> {

    boolean existsBySousFamilleIgnoreCaseAndFamilleProfessionnelleId(String sousFamille, Long familleProfessionnelleId);
}
