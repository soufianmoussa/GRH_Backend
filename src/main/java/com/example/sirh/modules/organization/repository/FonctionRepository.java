package com.example.sirh.modules.organization.repository;

import com.example.sirh.modules.organization.entity.FonctionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FonctionRepository extends JpaRepository<FonctionEntity, Long>, JpaSpecificationExecutor<FonctionEntity> {
}
