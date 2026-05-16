package com.example.sirh.modules.reference.mapper;


import com.example.sirh.modules.reference.dto.EmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.EmploiDto;
import com.example.sirh.modules.reference.entity.EmploiEntity;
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
