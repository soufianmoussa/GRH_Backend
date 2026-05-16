package com.example.sirh.mapper.echelle;


import com.example.sirh.dto.echelle.EchelleCreateUpdateRequest;
import com.example.sirh.dto.echelle.EchelleDto;
import com.example.sirh.entity.echelle.EchelleEntity;
import com.example.sirh.mapper.Diplome.NiveauDiplomeMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(componentModel = "spring", uses = {NiveauDiplomeMapper.class})
public interface EchelleMapper {


    EchelleDto toDto(EchelleEntity entity);

    EchelleEntity toEntity(EchelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(EchelleCreateUpdateRequest request,
                                 @MappingTarget EchelleEntity entity);

}
