package com.example.sirh.repository.FamilleEtEmploi;


import com.example.sirh.entity.FamilleEtEmploi.FamilleEmploiEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilleEmploiRepository extends JpaRepository<FamilleEmploiEntity, Long>,
        JpaSpecificationExecutor<FamilleEmploiEntity> {

    boolean existsByFamillesEmploiIgnoreCase(String famillesEmploi);
}
