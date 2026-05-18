package com.example.sirh.modules.finance.mapper;

import com.example.sirh.modules.finance.dto.PretFinancierCreateUpdateRequest;
import com.example.sirh.modules.finance.dto.PretFinancierDto;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PretFinancierMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    PretFinancierDto toDto(PretFinancierEntity entity);

    @Mapping(target = "agent", ignore = true)
    PretFinancierEntity toEntity(PretFinancierCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(PretFinancierCreateUpdateRequest request,
                                 @MappingTarget PretFinancierEntity entity);
}
