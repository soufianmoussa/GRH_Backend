package com.example.sirh.mapper.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleDto;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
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