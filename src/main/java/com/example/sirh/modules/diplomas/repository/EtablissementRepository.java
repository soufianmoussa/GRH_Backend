package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EtablissementRepository extends JpaRepository<EtablissementEntity, Long>, JpaSpecificationExecutor<EtablissementEntity> {
}
