package com.example.sirh.mapper.Echelon;

import com.example.sirh.dto.Echelon.AgentEchelonCreateUpdateRequest;
import com.example.sirh.dto.Echelon.AgentEchelonDto;
import com.example.sirh.entity.Echelon.AgentEchelonEntity;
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
