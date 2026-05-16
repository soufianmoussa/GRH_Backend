package com.example.sirh.repository.agent;

import com.example.sirh.entity.agent.AgentDocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentDocumentRepository extends JpaRepository<AgentDocumentEntity, Long> {

    List<AgentDocumentEntity> findByAgent_IdOrderByCreatedAtDesc(Long agentId);

    void deleteAllByAgent_Id(Long agentId);
}
