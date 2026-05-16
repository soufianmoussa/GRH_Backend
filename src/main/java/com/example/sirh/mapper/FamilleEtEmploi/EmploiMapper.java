package com.example.sirh.mapper.FamilleEtEmploi;


import com.example.sirh.dto.FamilleEtEmploi.EmploiCreateUpdateRequest;
import com.example.sirh.dto.FamilleEtEmploi.EmploiDto;
import com.example.sirh.entity.FamilleEtEmploi.EmploiEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EmploiMapper {

    @Mapping(source = "familleEmploi.id", target = "familleEmploiId")
    @Mapping(source = "familleEmploi.famillesEmploi", target = "famillesEmploi")
    EmploiDto toDto(EmploiEntity entity);

    // familleEmploi sera set dans le service à partir de familleEmploiId
    @Mapping(target = "familleEmploi", ignore = true)
    EmploiEntity toEntity(EmploiCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "familleEmploi", ignore = true)
    void updateEntityFromRequest(EmploiCreateUpdateRequest request,
                                 @MappingTarget EmploiEntity entity);
}
