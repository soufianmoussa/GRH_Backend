package com.example.sirh.repository.Prime;

import com.example.sirh.entity.Prime.PrimeExtraBudgEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PrimeRepository extends JpaRepository<PrimeExtraBudgEntity, Long>,
        JpaSpecificationExecutor<PrimeExtraBudgEntity> {
}