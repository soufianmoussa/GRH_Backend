package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.TypeEtablissementDto;
import com.example.sirh.entity.Diplome.TypeEtablissementEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TypeEtablissementMapper {

    TypeEtablissementDto toDto(TypeEtablissementEntity entity);

    TypeEtablissementEntity toEntity(TypeEtablissementCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(TypeEtablissementCreateUpdateRequest request, @MappingTarget TypeEtablissementEntity entity);
}
