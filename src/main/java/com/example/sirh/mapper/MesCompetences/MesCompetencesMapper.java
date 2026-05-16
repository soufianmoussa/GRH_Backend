package com.example.sirh.mapper.MesCompetences;

import com.example.sirh.dto.MesCompetences.MesCompetencesCreateUpdateRequest;
import com.example.sirh.dto.MesCompetences.MesCompetencesDto;
import com.example.sirh.entity.MesCompetences.MesCompetencesEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MesCompetencesMapper {

    MesCompetencesDto toDto(MesCompetencesEntity entity);

    MesCompetencesEntity toEntity(MesCompetencesCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(MesCompetencesCreateUpdateRequest request, @MappingTarget MesCompetencesEntity entity);
}