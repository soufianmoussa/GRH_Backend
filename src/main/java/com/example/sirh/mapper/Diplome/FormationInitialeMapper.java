package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.FormationInitialeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.FormationInitialeDto;
import com.example.sirh.entity.Diplome.FormationInitialeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FormationInitialeMapper {

    FormationInitialeDto toDto(FormationInitialeEntity entity);

    FormationInitialeEntity toEntity(FormationInitialeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(FormationInitialeCreateUpdateRequest request, @MappingTarget FormationInitialeEntity entity);
}
