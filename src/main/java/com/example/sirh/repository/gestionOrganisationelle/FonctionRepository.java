package com.example.sirh.repository.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FonctionRepository extends JpaRepository<FonctionEntity, Long>, JpaSpecificationExecutor<FonctionEntity> {
}
