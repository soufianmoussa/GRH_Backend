package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface NiveauDiplomeMapper {

    NiveauDiplomeDto toDto(NiveauDiplomeEntity entity);

    NiveauDiplomeEntity toEntity(NiveauDiplomeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(NiveauDiplomeCreateUpdateRequest request, @MappingTarget NiveauDiplomeEntity entity);
}
