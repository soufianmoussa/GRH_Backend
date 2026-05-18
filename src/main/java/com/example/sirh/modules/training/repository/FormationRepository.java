package com.example.sirh.modules.training.repository;

import com.example.sirh.modules.training.entity.FormationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<FormationEntity, Long>, JpaSpecificationExecutor<FormationEntity> {

    List<FormationEntity> findByAgent_MatriculeOrderByDateDebutDesc(String matricule);

    org.springframework.data.domain.Page<FormationEntity> findByAgent_MatriculeIn(java.util.Collection<String> matricules, org.springframework.data.domain.Pageable pageable);
}
