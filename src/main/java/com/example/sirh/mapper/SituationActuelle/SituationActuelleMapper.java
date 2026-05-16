package com.example.sirh.mapper.SituationActuelle;

import com.example.sirh.dto.SituationActuelle.SituationActuelleCreateUpdateRequest;
import com.example.sirh.dto.SituationActuelle.SituationActuelleDto;
import com.example.sirh.entity.SituationActuelle.SituationActuelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SituationActuelleMapper {

    SituationActuelleDto toDto(SituationActuelleEntity entity);

    SituationActuelleEntity toEntity(SituationActuelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(SituationActuelleCreateUpdateRequest request, @MappingTarget SituationActuelleEntity entity);
}