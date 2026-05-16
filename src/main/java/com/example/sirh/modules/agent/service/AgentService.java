package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.criteria.AgentCriteria;
import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.dto.AgentTravailDto;

import java.util.List;

public interface AgentService {

    AgentDTO create(AgentDTO dto);

    AgentDTO update(Long id, AgentDTO dto);

    List<AgentDTO> findAll();

    AgentDTO findById(Long id);

    List<AgentDTO> search(AgentCriteria criteria);

    List<AgentDTO> findAgentsByUniteId(Long uniteId);

    boolean isAssignedToPoste(Long agentId);

    void delete(Long id);

    AgentTravailDto findTravail(Long agentId);
}
