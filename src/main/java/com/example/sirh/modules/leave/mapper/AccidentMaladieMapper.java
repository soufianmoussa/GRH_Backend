package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.AccidentMaladieDto;
import com.example.sirh.modules.leave.entity.AccidentMaladie;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface AccidentMaladieMapper {

    @org.mapstruct.Mapping(source = "agent.id", target = "agentId")
    @org.mapstruct.Mapping(source = "agent.nom", target = "agentNom")
    @org.mapstruct.Mapping(source = "agent.prenom", target = "agentPrenom")
    @org.mapstruct.Mapping(source = "agent.matricule", target = "agentMatricule")
    AccidentMaladieDto toDto(AccidentMaladie entity);

    @org.mapstruct.Mapping(target = "agent", ignore = true)
    AccidentMaladie toEntity(AccidentMaladieCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @org.mapstruct.Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(
            AccidentMaladieCreateUpdateRequest request,
            @MappingTarget AccidentMaladie entity
    );
}
