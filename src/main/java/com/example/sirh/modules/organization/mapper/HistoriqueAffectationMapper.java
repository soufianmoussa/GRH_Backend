package com.example.sirh.modules.organization.mapper;

import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface HistoriqueAffectationMapper {

    HistoriqueAffectationDto toDto(HistoriqueAffectationEntity entity);

    HistoriqueAffectationEntity toEntity(HistoriqueAffectationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(HistoriqueAffectationCreateUpdateRequest request,
                                 @MappingTarget HistoriqueAffectationEntity entity);
}