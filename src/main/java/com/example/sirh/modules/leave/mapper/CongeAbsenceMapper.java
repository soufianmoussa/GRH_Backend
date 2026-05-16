package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeAbsenceDto;
import com.example.sirh.modules.leave.entity.CongeAbsence;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CongeAbsenceMapper {

    CongeAbsenceDto toDto(CongeAbsence entity);

    CongeAbsence toEntity(CongeAbsenceCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(CongeAbsenceCreateUpdateRequest request,
                                 @MappingTarget CongeAbsence entity);
}
