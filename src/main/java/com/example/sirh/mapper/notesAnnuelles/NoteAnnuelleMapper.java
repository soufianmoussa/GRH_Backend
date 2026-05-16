package com.example.sirh.mapper.notesAnnuelles;

import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleDto;
import com.example.sirh.entity.notesAnnuelles.NoteAnnuelleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface NoteAnnuelleMapper {

    NoteAnnuelleDto toDto(NoteAnnuelleEntity entity);

    NoteAnnuelleEntity toEntity(NoteAnnuelleCreateUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(NoteAnnuelleCreateUpdateRequest request,
                                 @MappingTarget NoteAnnuelleEntity entity);
}
