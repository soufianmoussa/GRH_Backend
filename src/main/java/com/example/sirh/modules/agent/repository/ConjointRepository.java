package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Conjoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConjointRepository extends JpaRepository<Conjoint, Long> {
    Optional<Conjoint> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
