package com.example.sirh.mapper.holidays;

import com.example.sirh.dto.holidays.JourFerieCreateUpdateRequest;
import com.example.sirh.dto.holidays.JourFerieDto;
import com.example.sirh.entity.holidays.JourFerie;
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
