package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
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
