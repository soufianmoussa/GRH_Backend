package com.example.sirh.modules.payroll.mapper;


import com.example.sirh.modules.payroll.dto.IndemnitePermanenteDto;
import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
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