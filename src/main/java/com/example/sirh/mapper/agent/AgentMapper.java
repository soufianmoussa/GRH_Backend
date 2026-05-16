package com.example.sirh.mapper.agent;

import com.example.sirh.dto.agent.AgentDTO;
import com.example.sirh.entity.agent.Agent;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgentMapper {

    Agent toEntity(AgentDTO dto);

    AgentDTO toDto(Agent entity);

    List<AgentDTO> toDtoList(List<Agent> entities);
}