package com.example.sirh.mapper.demandesConges;

import com.example.sirh.dto.demandesConges.HistoriqueSoldeCongeDto;
import com.example.sirh.entity.demandesConges.HistoriqueSoldeCongeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoriqueSoldeCongeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    HistoriqueSoldeCongeDto toDto(HistoriqueSoldeCongeEntity entity);
}
