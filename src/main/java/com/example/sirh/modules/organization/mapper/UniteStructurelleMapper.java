package com.example.sirh.modules.organization.mapper;

import com.example.sirh.modules.organization.dto.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.UniteStructurelleDto;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UniteStructurelleMapper {

    @Mapping(source = "parent.id", target = "parentId")
    UniteStructurelleDto toDto(UniteStructurelleEntity entity);

    @Mapping(target = "parent", ignore = true) // Handled in the service layer
    UniteStructurelleEntity toEntity(UniteStructurelleCreateUpdateRequest request);

    @Mapping(target = "parent", ignore = true) // Handled in the service layer
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(UniteStructurelleCreateUpdateRequest request, @MappingTarget UniteStructurelleEntity entity);
}