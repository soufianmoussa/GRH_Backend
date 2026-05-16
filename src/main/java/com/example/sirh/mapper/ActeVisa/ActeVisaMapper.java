package com.example.sirh.mapper.ActeVisa;

import com.example.sirh.dto.ActeVisa.ActeVisaCreateUpdateRequest;
import com.example.sirh.dto.ActeVisa.ActeVisaDto;
import com.example.sirh.entity.ActeVisa.ActeVisaEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ActeVisaMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    ActeVisaDto toDto(ActeVisaEntity entity);

    @Mapping(target = "agent", ignore = true)
    ActeVisaEntity toEntity(ActeVisaCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(ActeVisaCreateUpdateRequest request, @MappingTarget ActeVisaEntity entity);
}
