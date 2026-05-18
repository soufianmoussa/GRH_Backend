package com.example.sirh.modules.organization.mapper;
import com.example.sirh.modules.organization.dto.FonctionCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.FonctionDto;
import com.example.sirh.modules.organization.entity.FonctionEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FonctionMapper {

    FonctionDto toDto(FonctionEntity entity);

    FonctionEntity toEntity(FonctionCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(FonctionCreateUpdateRequest request, @MappingTarget FonctionEntity entity);
}
