package com.example.sirh.modules.career.mapper;

import com.example.sirh.modules.career.dto.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.NoteAnnuelleDto;
import com.example.sirh.modules.career.entity.NoteAnnuelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface NoteAnnuelleMapper {

    NoteAnnuelleDto toDto(NoteAnnuelleEntity entity);

    NoteAnnuelleEntity toEntity(NoteAnnuelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(NoteAnnuelleCreateUpdateRequest request,
                                 @MappingTarget NoteAnnuelleEntity entity);
}
