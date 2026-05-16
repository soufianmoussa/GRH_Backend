package com.example.sirh.modules.training.mapper;

import com.example.sirh.modules.training.dto.FormationCreateUpdateRequest;
import com.example.sirh.modules.training.dto.FormationDto;
import com.example.sirh.modules.training.entity.FormationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FormationMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    FormationDto toDto(FormationEntity entity);

    @Mapping(target = "agent", ignore = true)
    FormationEntity toEntity(FormationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(FormationCreateUpdateRequest request, @MappingTarget FormationEntity entity);
}
