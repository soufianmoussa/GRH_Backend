package com.example.sirh.repository.referentielDesCompetences;

import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GroupeCompetenceRepository  extends JpaRepository<GroupeCompetenceEntity, Long>, JpaSpecificationExecutor<GroupeCompetenceEntity> {

    boolean existsByNameIgnoreCase(String name);

}
