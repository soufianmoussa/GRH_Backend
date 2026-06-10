package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.dto.SanctionDto;
import com.example.sirh.modules.career.entity.Sanction;
import com.example.sirh.modules.career.enums.ActStatus;
import com.example.sirh.modules.career.enums.SanctionType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SanctionMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "matricule")
    @Mapping(source = "agent", target = "agentNomComplet", qualifiedByName = "agentFullName")
    @Mapping(source = "status", target = "statusLabel", qualifiedByName = "statusLabel")
    @Mapping(source = "sanctionType", target = "sanctionTypeLabel", qualifiedByName = "sanctionTypeLabel")
    @Mapping(target = "documentCount", expression = "java(entity.getDocuments() == null ? 0 : entity.getDocuments().size())")
    SanctionDto toDto(Sanction entity);

    List<SanctionDto> toDtoList(List<Sanction> entities);

    @Named("agentFullName")
    default String agentFullName(Agent agent) {
        if (agent == null) return null;
        String nom = agent.getNom() != null ? agent.getNom() : "";
        String prenom = agent.getPrenom() != null ? agent.getPrenom() : "";
        return (nom + " " + prenom).trim();
    }

    @Named("statusLabel")
    default String statusLabel(ActStatus status) {
        return status == null ? null : status.getLabel();
    }

    @Named("sanctionTypeLabel")
    default String sanctionTypeLabel(SanctionType type) {
        return type == null ? null : type.getLabel();
    }
}
