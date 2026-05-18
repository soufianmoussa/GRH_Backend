package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.FormationInitialeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.FormationInitialeDto;
import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FormationInitialeMapper {

    FormationInitialeDto toDto(FormationInitialeEntity entity);

    FormationInitialeEntity toEntity(FormationInitialeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(FormationInitialeCreateUpdateRequest request, @MappingTarget FormationInitialeEntity entity);
}
