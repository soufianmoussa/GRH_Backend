package com.example.sirh.modules.reference.mapper;

import com.example.sirh.modules.reference.dto.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleDto;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilleProfessionnelleMapper {

    FamilleProfessionnelleDto toDto(FamilleProfessionnelleEntity entity);

    FamilleProfessionnelleEntity toEntity(FamilleProfessionnelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FamilleProfessionnelleCreateUpdateRequest request,
                                 @MappingTarget FamilleProfessionnelleEntity entity);
}