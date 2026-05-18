package com.example.sirh.modules.agent.repository;

import com.example.sirh.modules.agent.entity.Enfant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnfantRepository extends JpaRepository<Enfant, Long> {
    List<Enfant> findAllByAgent_IdOrderByDateNaissanceAsc(Long agentId);
    void deleteAllByAgent_Id(Long agentId);
}
