package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.EtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EtablissementRepository extends JpaRepository<EtablissementEntity, Long>, JpaSpecificationExecutor<EtablissementEntity> {
}
