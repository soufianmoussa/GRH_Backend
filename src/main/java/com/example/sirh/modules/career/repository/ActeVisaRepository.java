package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.ActeVisaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ActeVisaRepository extends JpaRepository<ActeVisaEntity, Long>,
        JpaSpecificationExecutor<ActeVisaEntity> {
}
