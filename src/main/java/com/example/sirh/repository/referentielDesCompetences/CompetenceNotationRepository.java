package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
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
