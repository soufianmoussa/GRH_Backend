package com.example.sirh.modules.organization.mapper;

import com.example.sirh.modules.organization.dto.AffectationAgentPosteDto;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AffectationAgentPosteMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "poste.id", target = "posteId")
    @Mapping(source = "poste.libelleDuPoste", target = "posteLibelle")
    @Mapping(source = "poste.codeCourt", target = "posteCodeCourt")
    @Mapping(target = "uniteLibelle", ignore = true)
    AffectationAgentPosteDto toDto(AffectationAgentPosteEntity entity);
}
