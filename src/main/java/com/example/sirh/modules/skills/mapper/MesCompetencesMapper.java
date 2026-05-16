package com.example.sirh.modules.skills.mapper;

import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import com.example.sirh.modules.skills.entity.MesCompetencesEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MesCompetencesMapper {

    MesCompetencesDto toDto(MesCompetencesEntity entity);

    MesCompetencesEntity toEntity(MesCompetencesCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(MesCompetencesCreateUpdateRequest request, @MappingTarget MesCompetencesEntity entity);
}