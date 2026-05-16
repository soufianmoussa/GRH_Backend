package com.example.sirh.mapper.Prime;

import com.example.sirh.dto.Prime.PrimeCreateUpdateRequest;
import com.example.sirh.dto.Prime.PrimeDto;
import com.example.sirh.entity.Prime.PrimeExtraBudgEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PrimeMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "agent.nom", target = "agentNom")
    @Mapping(source = "agent.prenom", target = "agentPrenom")
    @Mapping(source = "agent.matricule", target = "agentMatricule")
    PrimeDto toDto(PrimeExtraBudgEntity entity);

    @Mapping(target = "agent", ignore = true)
    PrimeExtraBudgEntity toEntity(PrimeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "agent", ignore = true)
    void updateEntityFromRequest(PrimeCreateUpdateRequest request, @MappingTarget PrimeExtraBudgEntity entity);
}
