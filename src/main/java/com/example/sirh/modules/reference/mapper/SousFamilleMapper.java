package com.example.sirh.modules.reference.mapper;

import com.example.sirh.modules.reference.dto.SousFamilleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.SousFamilleDto;
import com.example.sirh.modules.reference.entity.SousFamilleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SousFamilleMapper {

    @Mapping(source = "familleProfessionnelle.id", target = "familleProfessionnelleId")
    @Mapping(source = "familleProfessionnelle.famille", target = "famille")
    SousFamilleDto toDto(SousFamilleEntity entity);

    @Mapping(target = "familleProfessionnelle", ignore = true)
    SousFamilleEntity toEntity(SousFamilleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "familleProfessionnelle", ignore = true)
    void updateEntityFromRequest(SousFamilleCreateUpdateRequest request,
                                 @MappingTarget SousFamilleEntity entity);
}
