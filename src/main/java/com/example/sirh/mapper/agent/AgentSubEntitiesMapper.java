package com.example.sirh.mapper.agent;

import com.example.sirh.dto.agent.*;
import com.example.sirh.entity.agent.*;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * Mapping entre entités de sous-domaine d'un agent et leurs DTOs.
 * Les champs `agent` et `id` sont ignorés à la construction : c'est le service
 * qui les positionne pour préserver la cohérence transactionnelle.
 */
@Mapper(componentModel = "spring")
public interface AgentSubEntitiesMapper {

    // Adresse
    Adresse toEntity(AdresseDto dto);
    AdresseDto toDto(Adresse entity);
    List<AdresseDto> toAdresseDtos(List<Adresse> entities);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(AdresseDto dto, @MappingTarget Adresse entity);

    // Coordonnées bancaires
    CoordonneesBancaires toEntity(CoordonneesBancairesDto dto);
    CoordonneesBancairesDto toDto(CoordonneesBancaires entity);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(CoordonneesBancairesDto dto, @MappingTarget CoordonneesBancaires entity);

    // Coordonnées professionnelles
    CoordonneesProfessionnelles toEntity(CoordonneesProfessionnellesDto dto);
    CoordonneesProfessionnellesDto toDto(CoordonneesProfessionnelles entity);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(CoordonneesProfessionnellesDto dto, @MappingTarget CoordonneesProfessionnelles entity);

    // Conjoint
    Conjoint toEntity(ConjointDto dto);
    ConjointDto toDto(Conjoint entity);
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(ConjointDto dto, @MappingTarget Conjoint entity);

    // Enfants
    Enfant toEntity(EnfantDto dto);
    EnfantDto toDto(Enfant entity);
    List<EnfantDto> toEnfantDtos(List<Enfant> entities);
}
