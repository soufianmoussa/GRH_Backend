package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.AgentDocumentCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AgentDocumentMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(target = "fileName", ignore = true)
    @Mapping(target = "fileContentType", ignore = true)
    @Mapping(target = "fileSize", ignore = true)
    @Mapping(target = "fileUrl", ignore = true)
    AgentDocumentDto toDto(AgentDocumentEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AgentDocumentEntity toEntity(AgentDocumentCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(AgentDocumentCreateUpdateRequest request, @MappingTarget AgentDocumentEntity entity);
}
