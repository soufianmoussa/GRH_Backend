package com.example.sirh.repository.mouvement;

import com.example.sirh.entity.mouvement.Mouvement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MouvementRepository extends JpaRepository<Mouvement, Long>, JpaSpecificationExecutor<Mouvement> {

    List<Mouvement> findByAgentIdAndAnnuleFalse(Long agentId);

    void deleteAllByAgentId(Long agentId);
}
