package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.CoordonneesBancaires;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordonneesBancairesRepository extends JpaRepository<CoordonneesBancaires, Long> {
    Optional<CoordonneesBancaires> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
