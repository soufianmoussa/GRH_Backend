package com.example.sirh.modules.reference.repository;

import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilleProfessionnelleRepository extends JpaRepository<FamilleProfessionnelleEntity, Long>,
        JpaSpecificationExecutor<FamilleProfessionnelleEntity> {

    boolean existsByFamilleIgnoreCase(String famille);
}
