package com.example.sirh.mapper.InitialisationMatricules;


import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MatriculeMapper {

    MatriculeDto toDto(MatriculeEntity entity);

    MatriculeEntity toEntity(MatriculeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(MatriculeCreateUpdateRequest request, @MappingTarget MatriculeEntity entity);
}
