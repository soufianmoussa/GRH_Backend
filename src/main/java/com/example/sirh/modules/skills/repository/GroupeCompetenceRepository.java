package com.example.sirh.modules.skills.repository;

import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GroupeCompetenceRepository  extends JpaRepository<GroupeCompetenceEntity, Long>, JpaSpecificationExecutor<GroupeCompetenceEntity> {

    boolean existsByNameIgnoreCase(String name);

}
