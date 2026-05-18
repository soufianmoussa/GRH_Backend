package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.AgentEchelonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentEchelonRepository extends JpaRepository<AgentEchelonEntity, Long>, JpaSpecificationExecutor<AgentEchelonEntity> {
}
