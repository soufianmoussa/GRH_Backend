package com.example.sirh.mapper.indemnites;


import com.example.sirh.dto.indemnites.IndemnitePermanenteDto;
import com.example.sirh.entity.indemnites.IndemnitePermanente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface IndemnitePermanenteMapper {
    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    IndemnitePermanenteDto toDto(IndemnitePermanente entity);

    @Mapping(target = "agent", ignore = true)
    IndemnitePermanente toEntity(IndemnitePermanenteDto dto);
}