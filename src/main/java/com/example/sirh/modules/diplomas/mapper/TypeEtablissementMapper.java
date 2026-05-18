package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementDto;
import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TypeEtablissementMapper {

    TypeEtablissementDto toDto(TypeEtablissementEntity entity);

    TypeEtablissementEntity toEntity(TypeEtablissementCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(TypeEtablissementCreateUpdateRequest request, @MappingTarget TypeEtablissementEntity entity);
}
