package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.AncienneteCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AncienneteDto;
import com.example.sirh.modules.career.entity.AncienneteEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AncienneteMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    AncienneteDto toDto(AncienneteEntity entity);

    @Mapping(target = "agent", ignore = true)
    AncienneteEntity toEntity(AncienneteCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(AncienneteCreateUpdateRequest request,
                                 @MappingTarget AncienneteEntity entity);
}
