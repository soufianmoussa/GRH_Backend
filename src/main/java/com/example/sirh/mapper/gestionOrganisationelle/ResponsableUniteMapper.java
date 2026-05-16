package com.example.sirh.mapper.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteDto;
import com.example.sirh.entity.gestionOrganisationelle.ResponsableUniteEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ResponsableUniteMapper {

    @Mapping(source = "unite.id", target = "uniteId")
    @Mapping(source = "unite.libelle", target = "uniteLibelle")
    @Mapping(source = "unite.type", target = "uniteType")
    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    ResponsableUniteDto toDto(ResponsableUniteEntity entity);

    @Mapping(target = "unite", ignore = true) // Handled in Service
    @Mapping(target = "agent", ignore = true) // Handled in Service
    ResponsableUniteEntity toEntity(ResponsableUniteCreateUpdateRequest request);

    @Mapping(target = "unite", ignore = true) // Handled in Service
    @Mapping(target = "agent", ignore = true) // Handled in Service
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ResponsableUniteCreateUpdateRequest request, @MappingTarget ResponsableUniteEntity entity);
}