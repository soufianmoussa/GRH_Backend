package com.example.sirh.modules.agent.mapper;


import com.example.sirh.modules.agent.dto.MatriculeCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.MatriculeDto;
import com.example.sirh.modules.agent.entity.MatriculeEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MatriculeMapper {

    MatriculeDto toDto(MatriculeEntity entity);

    MatriculeEntity toEntity(MatriculeCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(MatriculeCreateUpdateRequest request, @MappingTarget MatriculeEntity entity);
}
