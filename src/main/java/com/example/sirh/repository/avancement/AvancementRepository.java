package com.example.sirh.repository.avancement;


import com.example.sirh.entity.avancement.AvancementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AvancementRepository extends JpaRepository<AvancementEntity, Long>,
        JpaSpecificationExecutor<AvancementEntity> {

    Page<AvancementEntity> findByAgentId(Long agentId, Pageable pageable);
}
