package com.example.sirh.repository.Echelon;

import com.example.sirh.entity.Echelon.AgentEchelonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentEchelonRepository extends JpaRepository<AgentEchelonEntity, Long>, JpaSpecificationExecutor<AgentEchelonEntity> {
}
