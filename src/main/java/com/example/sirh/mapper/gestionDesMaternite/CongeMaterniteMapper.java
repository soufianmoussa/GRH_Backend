package com.example.sirh.mapper.gestionDesMaternite;

import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import com.example.sirh.entity.gestionDesMaternite.CongeMaternite;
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
