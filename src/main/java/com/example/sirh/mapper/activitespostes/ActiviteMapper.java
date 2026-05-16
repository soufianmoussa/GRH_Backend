package com.example.sirh.mapper.activitespostes;

import com.example.sirh.dto.activitespostes.ActiviteCreateUpdateRequest;
import com.example.sirh.dto.activitespostes.ActiviteDTO;
import com.example.sirh.entity.activitespostes.Activite;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ActiviteMapper {

    @Mapping(target = "posteTravailId", source = "posteTravail.id")
    @Mapping(target = "posteTravailDesignation", source = "posteTravail.designationObjet")
    ActiviteDTO toDto(Activite entity);

    @Mapping(target = "posteTravail", ignore = true)
    Activite toEntity(ActiviteCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "posteTravail", ignore = true)
    void updateEntity(ActiviteCreateUpdateRequest request, @MappingTarget Activite entity);
}
