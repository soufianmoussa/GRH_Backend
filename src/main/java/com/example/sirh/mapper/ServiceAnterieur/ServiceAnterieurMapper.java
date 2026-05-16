package com.example.sirh.mapper.ServiceAnterieur;

import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurDto;
import com.example.sirh.entity.ServiceAnterieur.ServiceAnterieurEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ServiceAnterieurMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    ServiceAnterieurDto toDto(ServiceAnterieurEntity entity);

    @Mapping(target = "agent", ignore = true)
    ServiceAnterieurEntity toEntity(ServiceAnterieurCreateUpdateRequest request);

    @Mapping(target = "agent", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ServiceAnterieurCreateUpdateRequest request,
                                 @MappingTarget ServiceAnterieurEntity entity);
}
