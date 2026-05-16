package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.EtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.EtablissementDto;
import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {TypeEtablissementMapper.class})
public interface EtablissementMapper {

    EtablissementDto toDto(EtablissementEntity entity);

    @Mapping(target = "typeEtab", ignore = true)
    EtablissementEntity toEntity(EtablissementCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "typeEtab", ignore = true)
    void updateEntity(EtablissementCreateUpdateRequest request, @MappingTarget EtablissementEntity entity);
}
