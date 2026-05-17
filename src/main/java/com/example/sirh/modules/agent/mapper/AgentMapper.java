package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.mapper.EchelleMapper;
import com.example.sirh.modules.career.mapper.EchelonMapper;
import com.example.sirh.modules.career.mapper.GradeMapper;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {GradeMapper.class, EchelleMapper.class, EchelonMapper.class})
public interface AgentMapper {

    Agent toEntity(AgentDTO dto);

    AgentDTO toDto(Agent entity);

    List<AgentDTO> toDtoList(List<Agent> entities);
}
