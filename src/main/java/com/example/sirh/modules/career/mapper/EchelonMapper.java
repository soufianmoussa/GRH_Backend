package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.mapper.EchelleMapper;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {EchelleMapper.class})
public interface EchelonMapper {

    EchelonDto toDto(EchelonEntity entity);

    EchelonEntity toEntity(EchelonCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(EchelonCreateUpdateRequest request,
                                 @MappingTarget EchelonEntity entity);
}
