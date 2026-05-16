package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.HistoriqueSoldeCongeDto;
import com.example.sirh.modules.leave.entity.HistoriqueSoldeCongeEntity;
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
