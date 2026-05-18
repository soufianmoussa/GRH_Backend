package com.example.sirh.modules.reference.repository;


import com.example.sirh.modules.reference.entity.EmploiEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EmploiRepository extends JpaRepository<EmploiEntity, Long>,
        JpaSpecificationExecutor<EmploiEntity> {

    boolean existsByEmploiIgnoreCaseAndFamilleEmploiId(String emploi, Long familleEmploiId);
}
