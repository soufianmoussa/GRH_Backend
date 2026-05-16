package com.example.sirh.mapper.demandesConges;

import com.example.sirh.dto.demandesConges.TypeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.TypeCongeDto;
import com.example.sirh.entity.demandesConges.TypeCongeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TypeCongeMapper {

    TypeCongeDto toDto(TypeCongeEntity entity);

    @Mapping(target = "id", ignore = true)
    TypeCongeEntity toEntity(TypeCongeCreateUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(TypeCongeCreateUpdateRequest request, @MappingTarget TypeCongeEntity entity);
}
