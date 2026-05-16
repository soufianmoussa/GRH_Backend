package com.example.sirh.mapper.FamilleEtEmploi;

import com.example.sirh.dto.FamilleEtEmploi.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.dto.FamilleEtEmploi.FamilleEmploiDto;
import com.example.sirh.entity.FamilleEtEmploi.FamilleEmploiEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilleEmploiMapper {

    FamilleEmploiDto toDto(FamilleEmploiEntity entity);

    FamilleEmploiEntity toEntity(FamilleEmploiCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FamilleEmploiCreateUpdateRequest request,
                                 @MappingTarget FamilleEmploiEntity entity);
}
