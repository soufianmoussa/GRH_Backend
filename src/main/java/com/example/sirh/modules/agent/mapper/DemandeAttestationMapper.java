package com.example.sirh.modules.agent.mapper;

import com.example.sirh.modules.agent.dto.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.DemandeAttestationDto;
import com.example.sirh.modules.agent.entity.DemandeAttestationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DemandeAttestationMapper {

    DemandeAttestationDto toDto(DemandeAttestationEntity entity);

    DemandeAttestationEntity toEntity(DemandeAttestationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(DemandeAttestationCreateUpdateRequest request,
                                 @MappingTarget DemandeAttestationEntity entity);
}
