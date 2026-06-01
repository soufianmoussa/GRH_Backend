package com.example.sirh.modules.diplomas.repository;


import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiplomeRepository extends JpaRepository<DiplomeEntity, Long>, JpaSpecificationExecutor<DiplomeEntity> {

    boolean existsByAgentIdAndNiveauAndSpecialite(Long agentId, String niveau, String specialite);

    List<DiplomeEntity> findByAgent_MatriculeOrderByDateObtentionDesc(String matricule);

    long countByAgent_Id(Long agentId);
}
