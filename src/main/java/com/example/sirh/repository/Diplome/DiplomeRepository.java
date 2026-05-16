package com.example.sirh.repository.Diplome;


import com.example.sirh.entity.Diplome.DiplomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiplomeRepository extends JpaRepository<DiplomeEntity, Long>, JpaSpecificationExecutor<DiplomeEntity> {

    boolean existsByAgentIdAndNiveauIdAndSpecialiteId(Long agentId, Long niveauId, Long specialiteId);

    List<DiplomeEntity> findByAgent_MatriculeOrderByDateObtentionDesc(String matricule);
}
