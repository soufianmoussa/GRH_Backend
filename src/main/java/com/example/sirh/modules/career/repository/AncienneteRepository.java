package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.AncienneteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AncienneteRepository extends JpaRepository<AncienneteEntity, Long>,
        JpaSpecificationExecutor<AncienneteEntity> {
}
