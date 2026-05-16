package com.example.sirh.mapper.Echelon;

import com.example.sirh.dto.Echelon.EchelonCreateUpdateRequest;
import com.example.sirh.dto.Echelon.EchelonDto;
import com.example.sirh.entity.Echelon.EchelonEntity;
import com.example.sirh.mapper.echelle.EchelleMapper;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {EchelleMapper.class})
public interface EchelonMapper {

    EchelonDto toDto(EchelonEntity entity);

    EchelonEntity toEntity(EchelonCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(EchelonCreateUpdateRequest request,
                                 @MappingTarget EchelonEntity entity);
}
