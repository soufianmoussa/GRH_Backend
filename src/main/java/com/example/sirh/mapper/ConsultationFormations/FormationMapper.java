package com.example.sirh.mapper.ConsultationFormations;

import com.example.sirh.dto.ConsultationFormations.FormationCreateUpdateRequest;
import com.example.sirh.dto.ConsultationFormations.FormationDto;
import com.example.sirh.entity.ConsultationFormations.FormationEntity;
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
