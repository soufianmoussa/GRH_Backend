package com.example.sirh.modules.skills.repository;

import com.example.sirh.modules.skills.entity.CompetenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CompetenceRepository extends JpaRepository<CompetenceEntity, Long>,
        JpaSpecificationExecutor<CompetenceEntity> {
}
