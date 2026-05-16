package com.example.sirh.repository.agent;

import com.example.sirh.entity.agent.Enfant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnfantRepository extends JpaRepository<Enfant, Long> {
    List<Enfant> findAllByAgent_IdOrderByDateNaissanceAsc(Long agentId);
    void deleteAllByAgent_Id(Long agentId);
}
