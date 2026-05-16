package com.example.sirh.mapper.gestionDesAbsences;

import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceDto;
import com.example.sirh.entity.gestionDesAbsences.CongeAbsence;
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
