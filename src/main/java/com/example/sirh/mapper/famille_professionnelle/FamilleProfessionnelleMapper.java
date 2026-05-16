package com.example.sirh.mapper.famille_professionnelle;

import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleDto;
import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilleProfessionnelleMapper {

    FamilleProfessionnelleDto toDto(FamilleProfessionnelleEntity entity);

    FamilleProfessionnelleEntity toEntity(FamilleProfessionnelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FamilleProfessionnelleCreateUpdateRequest request,
                                 @MappingTarget FamilleProfessionnelleEntity entity);
}