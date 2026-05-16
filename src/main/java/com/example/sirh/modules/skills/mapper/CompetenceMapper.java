package com.example.sirh.modules.skills.mapper;

import com.example.sirh.modules.skills.dto.CompetenceDto;
import com.example.sirh.modules.skills.entity.CompetenceEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CompetenceMapper {

    @Mapping(target = "groupeId", source = "groupe.id")
    @Mapping(target = "groupeName", source = "groupe.name")
    CompetenceDto toDto(CompetenceEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget CompetenceEntity entity, String competence, String description);
}