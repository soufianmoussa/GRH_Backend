package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.NiveauDiplomeDto;
import com.example.sirh.entity.Diplome.NiveauDiplomeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface NiveauDiplomeMapper {

    NiveauDiplomeDto toDto(NiveauDiplomeEntity entity);

    NiveauDiplomeEntity toEntity(NiveauDiplomeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(NiveauDiplomeCreateUpdateRequest request, @MappingTarget NiveauDiplomeEntity entity);
}
