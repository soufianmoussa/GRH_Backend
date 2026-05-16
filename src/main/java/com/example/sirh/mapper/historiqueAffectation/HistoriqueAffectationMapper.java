package com.example.sirh.mapper.historiqueAffectation;

import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationDto;
import com.example.sirh.entity.historiqueAffectation.HistoriqueAffectationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface HistoriqueAffectationMapper {

    HistoriqueAffectationDto toDto(HistoriqueAffectationEntity entity);

    HistoriqueAffectationEntity toEntity(HistoriqueAffectationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(HistoriqueAffectationCreateUpdateRequest request,
                                 @MappingTarget HistoriqueAffectationEntity entity);
}