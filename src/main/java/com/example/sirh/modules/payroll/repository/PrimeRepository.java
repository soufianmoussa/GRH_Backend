package com.example.sirh.modules.payroll.repository;

import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PrimeRepository extends JpaRepository<PrimeExtraBudgEntity, Long>,
        JpaSpecificationExecutor<PrimeExtraBudgEntity> {
}