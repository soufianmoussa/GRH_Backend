package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.entity.Agent;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgentMapper {

    Agent toEntity(AgentDTO dto);

    AgentDTO toDto(Agent entity);

    List<AgentDTO> toDtoList(List<Agent> entities);
}