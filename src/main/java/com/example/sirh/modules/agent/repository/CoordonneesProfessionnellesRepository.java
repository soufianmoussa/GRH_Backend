package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.CoordonneesProfessionnelles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordonneesProfessionnellesRepository extends JpaRepository<CoordonneesProfessionnelles, Long> {
    Optional<CoordonneesProfessionnelles> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
