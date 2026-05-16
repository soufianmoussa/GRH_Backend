package com.example.sirh.modules.career.repository;

import com.example.sirh.modules.career.entity.Mouvement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MouvementRepository extends JpaRepository<Mouvement, Long>, JpaSpecificationExecutor<Mouvement> {

    List<Mouvement> findByAgentIdAndAnnuleFalse(Long agentId);

    void deleteAllByAgentId(Long agentId);
}
