package com.example.sirh.repository.agent;

import com.example.sirh.entity.agent.CoordonneesBancaires;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordonneesBancairesRepository extends JpaRepository<CoordonneesBancaires, Long> {
    Optional<CoordonneesBancaires> findByAgent_Id(Long agentId);

    void deleteByAgent_Id(Long agentId);
}
