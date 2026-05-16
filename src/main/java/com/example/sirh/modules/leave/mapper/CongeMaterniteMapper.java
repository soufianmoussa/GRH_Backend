package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeMaterniteDto;
import com.example.sirh.modules.leave.entity.CongeMaternite;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CongeMaterniteMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    CongeMaterniteDto toDto(CongeMaternite entity);

    @Mapping(target = "agent", ignore = true)
    CongeMaternite toEntity(CongeMaterniteCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(
            CongeMaterniteCreateUpdateRequest request,
            @MappingTarget CongeMaternite entity
    );
}
