package com.example.sirh.mapper.avancement;

import com.example.sirh.dto.avancement.AvancementCreateUpdateRequest;
import com.example.sirh.dto.avancement.AvancementDto;
import com.example.sirh.entity.avancement.AvancementEntity;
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

