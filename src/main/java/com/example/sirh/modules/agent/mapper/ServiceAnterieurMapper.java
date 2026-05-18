package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.ServiceAnterieurDto;
import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServiceAnterieurMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    ServiceAnterieurDto toDto(ServiceAnterieurEntity entity);

    @Mapping(target = "agent", ignore = true)
    ServiceAnterieurEntity toEntity(ServiceAnterieurCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ServiceAnterieurCreateUpdateRequest request,
                                 @MappingTarget ServiceAnterieurEntity entity);
}
