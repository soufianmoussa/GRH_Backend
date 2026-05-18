package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.AgentEchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AgentEchelonDto;
import com.example.sirh.modules.career.entity.AgentEchelonEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = {EchelonMapper.class})
public interface AgentEchelonMapper {

    AgentEchelonDto toDto(AgentEchelonEntity entity);

    AgentEchelonEntity toEntity(AgentEchelonCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(AgentEchelonCreateUpdateRequest request,
                                 @MappingTarget AgentEchelonEntity entity);

}
