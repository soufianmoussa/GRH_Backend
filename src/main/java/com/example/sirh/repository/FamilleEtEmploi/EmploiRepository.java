package com.example.sirh.repository.FamilleEtEmploi;


import com.example.sirh.entity.FamilleEtEmploi.EmploiEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EmploiRepository extends JpaRepository<EmploiEntity, Long>,
        JpaSpecificationExecutor<EmploiEntity> {

    boolean existsByEmploiIgnoreCaseAndFamilleEmploiId(String emploi, Long familleEmploiId);
}
