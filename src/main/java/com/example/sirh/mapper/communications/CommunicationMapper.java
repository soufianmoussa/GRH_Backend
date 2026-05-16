package com.example.sirh.mapper.communications;

import com.example.sirh.dto.communications.CommunicationCreateUpdateRequest;
import com.example.sirh.dto.communications.CommunicationDto;
import com.example.sirh.entity.communications.CommunicationEntity;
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
