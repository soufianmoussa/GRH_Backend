package com.example.sirh.repository.agent;

import com.example.sirh.entity.agent.Conjoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConjointRepository extends JpaRepository<Conjoint, Long> {
    Optional<Conjoint> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
