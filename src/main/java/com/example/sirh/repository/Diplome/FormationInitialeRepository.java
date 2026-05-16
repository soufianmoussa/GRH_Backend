package com.example.sirh.repository.Diplome;

import com.example.sirh.entity.Diplome.FormationInitialeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface FormationInitialeRepository extends JpaRepository<FormationInitialeEntity, Long>, JpaSpecificationExecutor<FormationInitialeEntity> {
}
