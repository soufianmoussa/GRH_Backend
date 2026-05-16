package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.SituationActuelleCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.SituationActuelleDto;
import com.example.sirh.modules.agent.entity.SituationActuelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SituationActuelleMapper {

    SituationActuelleDto toDto(SituationActuelleEntity entity);

    SituationActuelleEntity toEntity(SituationActuelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(SituationActuelleCreateUpdateRequest request, @MappingTarget SituationActuelleEntity entity);
}