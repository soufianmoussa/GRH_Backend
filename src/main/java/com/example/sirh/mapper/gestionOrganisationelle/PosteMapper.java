package com.example.sirh.mapper.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.PosteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import com.example.sirh.entity.gestionOrganisationelle.PosteEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PosteMapper {

    @Mapping(target = "uniteStructurelleId", source = "uniteStructurelle.id")
    @Mapping(target = "uniteStructurelleLibelle", source = "uniteStructurelle.libelle")
    @Mapping(target = "fonctionId", source = "fonction.id")
    @Mapping(target = "fonctionLibelle", source = "fonction.libelle")
    @Mapping(target = "posteTravailId", source = "posteTravail.id")
    @Mapping(target = "posteTravailDesignation", source = "posteTravail.designationObjet")
    PosteDto toDto(PosteEntity entity);

    @Mapping(target = "uniteStructurelle", ignore = true)
    @Mapping(target = "fonction", ignore = true)
    @Mapping(target = "posteTravail", ignore = true)
    PosteEntity toEntity(PosteCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "uniteStructurelle", ignore = true)
    @Mapping(target = "fonction", ignore = true)
    @Mapping(target = "posteTravail", ignore = true)
    void updateEntity(PosteCreateUpdateRequest request, @MappingTarget PosteEntity entity);
}
