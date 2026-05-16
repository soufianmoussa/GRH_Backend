package com.example.sirh.mapper.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationDto;
import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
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
