package com.example.sirh.mapper.demandesConges;

import com.example.sirh.dto.demandesConges.SoldeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.SoldeCongeDto;
import com.example.sirh.entity.demandesConges.SoldeCongeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SoldeCongeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    SoldeCongeDto toDto(SoldeCongeEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agent", ignore = true)  // Resolved in service via agentId
    SoldeCongeEntity toEntity(SoldeCongeCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)  // Resolved in service via agentId
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(SoldeCongeCreateUpdateRequest request,
                                 @MappingTarget SoldeCongeEntity entity);
}
