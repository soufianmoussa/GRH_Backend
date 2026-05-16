package com.example.sirh.repository.agent;

import com.example.sirh.entity.agent.CoordonneesProfessionnelles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordonneesProfessionnellesRepository extends JpaRepository<CoordonneesProfessionnelles, Long> {
    Optional<CoordonneesProfessionnelles> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
