package com.example.sirh.modules.skills.repository;

import com.example.sirh.modules.skills.entity.CompetenceNotationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompetenceNotationRepository extends JpaRepository<CompetenceNotationEntity, Long> {

    List<CompetenceNotationEntity> findAllByAgentId(Long agentId);

    Optional<CompetenceNotationEntity> findByAgentIdAndCompetenceId(Long agentId, Long competenceId);

    void deleteAllByAgentId(Long agentId);
}
