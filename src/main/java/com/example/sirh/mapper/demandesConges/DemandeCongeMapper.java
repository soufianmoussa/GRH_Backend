package com.example.sirh.mapper.demandesConges;

import com.example.sirh.dto.demandesConges.DemandeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.DemandeCongeDto;
import com.example.sirh.entity.demandesConges.DemandeCongeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DemandeCongeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    DemandeCongeDto toDto(DemandeCongeEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agent", ignore = true)        // Resolved in service via agentId
    @Mapping(target = "statut", ignore = true)        // Set by service (default EN_ATTENTE)
    @Mapping(target = "duree", ignore = true)          // Computed by service
    @Mapping(target = "dateCreation", ignore = true)   // Set by service
    DemandeCongeEntity toEntity(DemandeCongeCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)         // Resolved in service via agentId
    @Mapping(target = "statut", ignore = true)        // Not updatable via this request
    @Mapping(target = "duree", ignore = true)          // Recomputed by service
    @Mapping(target = "dateCreation", ignore = true)   // Immutable
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(DemandeCongeCreateUpdateRequest request,
                                 @MappingTarget DemandeCongeEntity entity);
}
