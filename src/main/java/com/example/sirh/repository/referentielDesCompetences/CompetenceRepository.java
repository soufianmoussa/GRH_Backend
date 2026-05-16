package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CompetenceRepository extends JpaRepository<CompetenceEntity, Long>,
        JpaSpecificationExecutor<CompetenceEntity> {
}
