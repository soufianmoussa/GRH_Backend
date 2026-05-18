package com.example.sirh.modules.diplomas.repository;

import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FormationInitialeRepository extends JpaRepository<FormationInitialeEntity, Long>, JpaSpecificationExecutor<FormationInitialeEntity> {
}
