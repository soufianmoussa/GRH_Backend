package com.example.sirh.modules.communications.mapper;

import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import com.example.sirh.modules.communications.entity.CommunicationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CommunicationMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    CommunicationDto toDto(CommunicationEntity entity);

    @Mapping(target = "agent", ignore = true)
    CommunicationEntity toEntity(CommunicationCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(CommunicationCreateUpdateRequest request, @MappingTarget CommunicationEntity entity);
}
