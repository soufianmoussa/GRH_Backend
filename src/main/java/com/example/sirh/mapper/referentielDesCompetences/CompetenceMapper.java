package com.example.sirh.mapper.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CompetenceMapper {

    @Mapping(target = "groupeId", source = "groupe.id")
    @Mapping(target = "groupeName", source = "groupe.name")
    CompetenceDto toDto(CompetenceEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget CompetenceEntity entity, String competence, String description);
}