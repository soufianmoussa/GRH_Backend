package com.example.sirh.mapper.DemandeAttestation;

import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DemandeAttestationMapper {

    DemandeAttestationDto toDto(DemandeAttestationEntity entity);

    DemandeAttestationEntity toEntity(DemandeAttestationCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(DemandeAttestationCreateUpdateRequest request,
                                 @MappingTarget DemandeAttestationEntity entity);
}
