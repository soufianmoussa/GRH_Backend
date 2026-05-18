package com.example.sirh.modules.career.mapper;


import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.diplomas.mapper.NiveauDiplomeMapper;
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
