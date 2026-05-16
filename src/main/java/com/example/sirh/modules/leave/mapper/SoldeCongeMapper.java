package com.example.sirh.modules.leave.mapper;

import com.example.sirh.modules.leave.dto.SoldeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeDto;
import com.example.sirh.modules.leave.entity.SoldeCongeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SoldeCongeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    SoldeCongeDto toDto(SoldeCongeEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agent", ignore = true)  // Resolved in service via agentId
    SoldeCongeEntity toEntity(SoldeCongeCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)  // Resolved in service via agentId
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(SoldeCongeCreateUpdateRequest request,
                                 @MappingTarget SoldeCongeEntity entity);
}
