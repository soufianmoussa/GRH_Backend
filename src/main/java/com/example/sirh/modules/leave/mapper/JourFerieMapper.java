package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;
import com.example.sirh.modules.leave.entity.JourFerie;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface JourFerieMapper {

    JourFerieDto toDto(JourFerie entity);

    @Mapping(target = "id", ignore = true)
    JourFerie toEntity(JourFerieCreateUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(JourFerieCreateUpdateRequest request, @MappingTarget JourFerie entity);
}
