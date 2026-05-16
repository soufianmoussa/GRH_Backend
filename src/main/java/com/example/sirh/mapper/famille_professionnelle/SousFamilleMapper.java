package com.example.sirh.mapper.famille_professionnelle;

import com.example.sirh.dto.famille_professionnelle.SousFamilleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.SousFamilleDto;
import com.example.sirh.entity.famille_professionnelle.SousFamilleEntity;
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
