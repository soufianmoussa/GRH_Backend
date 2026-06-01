package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.GradeCreateUpdateRequest;
import com.example.sirh.modules.career.dto.GradeDto;
import com.example.sirh.modules.career.entity.GradeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GradeMapper {

    GradeDto toDto(GradeEntity entity);

    @Mapping(target = "active", expression = "java(request.getActive() == null || request.getActive())")
    GradeEntity toEntity(GradeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(GradeCreateUpdateRequest request, @MappingTarget GradeEntity entity);
}
