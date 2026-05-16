package com.example.sirh.mapper.Diplome;

import com.example.sirh.dto.Diplome.DiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.DiplomeDto;
import com.example.sirh.entity.Diplome.DiplomeEntity;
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
