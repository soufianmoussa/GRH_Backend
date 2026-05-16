package com.example.sirh.modules.organization.mapper;

import com.example.sirh.modules.organization.dto.PosteTravailDTO;
import com.example.sirh.modules.organization.entity.Activite;
import com.example.sirh.modules.organization.entity.PosteTravail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PosteTravailMapper {

    @Mapping(target = "familleProfessionnelleId", source = "familleProfessionnelleEntity.id")
    @Mapping(target = "familleProfessionnelleLibelle", source = "familleProfessionnelleEntity.famille")
    @Mapping(target = "familleEmploiId", source = "familleEmploiEntity.id")
    @Mapping(target = "familleEmploiLibelle", source = "familleEmploiEntity.famillesEmploi")
    @Mapping(target = "emploiId", source = "emploiEntity.id")
    @Mapping(target = "emploiLibelle", source = "emploiEntity.emploi")
    @Mapping(target = "activiteIds", source = "activites", qualifiedByName = "mapActiviteIds")
    PosteTravailDTO toDto(PosteTravail entity);

    @Mapping(target = "familleProfessionnelleEntity", ignore = true)
    @Mapping(target = "familleEmploiEntity", ignore = true)
    @Mapping(target = "emploiEntity", ignore = true)
    @Mapping(target = "activites", ignore = true)
    PosteTravail toEntity(PosteTravailDTO dto);

    @Named("mapActiviteIds")
    default List<Long> mapActiviteIds(List<Activite> activites) {
        if (activites == null) return null;
        return activites.stream().map(Activite::getId).collect(Collectors.toList());
    }
}
