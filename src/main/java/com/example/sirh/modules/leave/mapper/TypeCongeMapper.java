package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.TypeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.TypeCongeDto;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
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
