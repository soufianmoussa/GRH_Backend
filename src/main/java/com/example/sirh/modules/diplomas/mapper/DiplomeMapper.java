package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DiplomeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(target = "scanUrl", ignore = true)
    @Mapping(target = "scanFileName", ignore = true)
    DiplomeDto toDto(DiplomeEntity entity);

    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "id", ignore = true)
    DiplomeEntity toEntity(DiplomeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromRequest(DiplomeCreateUpdateRequest request, @MappingTarget DiplomeEntity entity);
}
