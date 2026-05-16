package com.example.sirh.modules.reference.repository;


import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilleEmploiRepository extends JpaRepository<FamilleEmploiEntity, Long>,
        JpaSpecificationExecutor<FamilleEmploiEntity> {

    boolean existsByFamillesEmploiIgnoreCase(String famillesEmploi);
}
