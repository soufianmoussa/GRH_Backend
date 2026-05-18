package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.agent.dto.AgentFullDto;

public interface AgentCreationService {

    AgentFullDto createFull(AgentCreateRequest req);

    AgentFullDto updateFull(Long agentId, AgentCreateRequest req);

    AgentFullDto findFullById(Long agentId);
}
