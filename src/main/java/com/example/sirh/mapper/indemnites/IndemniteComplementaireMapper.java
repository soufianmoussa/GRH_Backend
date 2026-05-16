package com.example.sirh.mapper.indemnites;

import com.example.sirh.dto.indemnites.IndemniteComplementaireDto;
import com.example.sirh.entity.indemnites.IndemniteComplementaire;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IndemniteComplementaireMapper {
    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    IndemniteComplementaireDto toDto(IndemniteComplementaire entity);

    @Mapping(target = "agent", ignore = true)
    IndemniteComplementaire toEntity(IndemniteComplementaireDto dto);
}