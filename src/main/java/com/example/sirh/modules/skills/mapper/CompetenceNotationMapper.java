package com.example.sirh.modules.skills.mapper;

import com.example.sirh.modules.skills.dto.CompetenceNotationDto;
import com.example.sirh.modules.skills.entity.CompetenceNotationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompetenceNotationMapper {

    @Mapping(target = "agentId", source = "agent.id")
    @Mapping(target = "agentName", expression = "java(entity.getAgent().getNom() + \" \" + entity.getAgent().getPrenom())")
    @Mapping(target = "competenceId", source = "competence.id")
    @Mapping(target = "competenceName", source = "competence.competence")
    @Mapping(target = "notationLabel", source = "notation.label")
    CompetenceNotationDto toDto(CompetenceNotationEntity entity);
}
