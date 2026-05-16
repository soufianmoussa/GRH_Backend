package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.SpecialiteCreateUpdateRequest;
import com.example.sirh.dto.Diplome.SpecialiteDto;
import com.example.sirh.entity.Diplome.SpecialiteEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {FormationInitialeMapper.class})
public interface SpecialiteMapper {

    SpecialiteDto toDto(SpecialiteEntity entity);

    @Mapping(target = "formationInitiale", ignore = true)
    SpecialiteEntity toEntity(SpecialiteCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "formationInitiale", ignore = true)
    void updateEntity(SpecialiteCreateUpdateRequest request, @MappingTarget SpecialiteEntity entity);
}
