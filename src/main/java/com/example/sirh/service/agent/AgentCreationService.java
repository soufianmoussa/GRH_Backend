package com.example.sirh.service.agent;

import com.example.sirh.dto.agent.AgentCreateRequest;
import com.example.sirh.dto.agent.AgentFullDto;

public interface AgentCreationService {

    AgentFullDto createFull(AgentCreateRequest req);

    AgentFullDto updateFull(Long agentId, AgentCreateRequest req);

    AgentFullDto findFullById(Long agentId);
}
