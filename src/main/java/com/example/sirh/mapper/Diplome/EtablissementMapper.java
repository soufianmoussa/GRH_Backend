package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.EtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.EtablissementDto;
import com.example.sirh.entity.Diplome.EtablissementEntity;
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
