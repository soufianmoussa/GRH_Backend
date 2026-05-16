package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.AvancementCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AvancementDto;
import com.example.sirh.modules.career.entity.AvancementEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AvancementMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    AvancementDto toDto(AvancementEntity entity);

    @Mapping(target = "agent", ignore = true)
    AvancementEntity toEntity(AvancementCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(AvancementCreateUpdateRequest request,
                                 @MappingTarget AvancementEntity entity);
}

