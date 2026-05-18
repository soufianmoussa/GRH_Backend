package com.example.sirh.modules.diplomas.mapper;

import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {
    NiveauDiplomeMapper.class,
    EtablissementMapper.class,
    SpecialiteMapper.class
})
public interface DiplomeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    DiplomeDto toDto(DiplomeEntity entity);

    @Mapping(target = "niveau", ignore = true)
    @Mapping(target = "etablissement", ignore = true)
    @Mapping(target = "specialite", ignore = true)
    @Mapping(target = "agent", ignore = true)
    DiplomeEntity toEntity(DiplomeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "niveau", ignore = true)
    @Mapping(target = "etablissement", ignore = true)
    @Mapping(target = "specialite", ignore = true)
    @Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(DiplomeCreateUpdateRequest request, @MappingTarget DiplomeEntity entity);
}
