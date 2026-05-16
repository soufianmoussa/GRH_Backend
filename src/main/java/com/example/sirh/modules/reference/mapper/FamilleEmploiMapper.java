package com.example.sirh.modules.reference.mapper;

import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FamilleEmploiMapper {

    FamilleEmploiDto toDto(FamilleEmploiEntity entity);

    FamilleEmploiEntity toEntity(FamilleEmploiCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(FamilleEmploiCreateUpdateRequest request,
                                 @MappingTarget FamilleEmploiEntity entity);
}
