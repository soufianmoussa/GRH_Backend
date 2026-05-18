package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.MouvementDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.Mouvement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MouvementMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "matricule")
    @Mapping(source = "agent", target = "agentNomComplet", qualifiedByName = "agentFullName")
    MouvementDto toDto(Mouvement entity);

    @Mapping(source = "agentId", target = "agent.id")
    Mouvement toEntity(MouvementDto dto);

    List<MouvementDto> toDtoList(List<Mouvement> entities);

    @Named("agentFullName")
    default String agentFullName(Agent agent) {
        if (agent == null) return null;
        String nom = agent.getNom() != null ? agent.getNom() : "";
        String prenom = agent.getPrenom() != null ? agent.getPrenom() : "";
        return (nom + " " + prenom).trim();
    }
}
