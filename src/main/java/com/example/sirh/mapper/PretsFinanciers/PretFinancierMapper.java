package com.example.sirh.mapper.PretsFinanciers;

import com.example.sirh.dto.PretsFinanciers.PretFinancierCreateUpdateRequest;
import com.example.sirh.dto.PretsFinanciers.PretFinancierDto;
import com.example.sirh.entity.PretsFinanciers.PretFinancierEntity;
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
