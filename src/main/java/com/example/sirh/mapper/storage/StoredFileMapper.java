package com.example.sirh.mapper.storage;

import com.example.sirh.dto.storage.StoredFileDto;
import com.example.sirh.entity.storage.StoredFile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StoredFileMapper {

    @Mapping(source = "agent.id", target = "agentId")
    @Mapping(source = "demandeConge.id", target = "demandeCongeId")
    @Mapping(source = "demandeModification.id", target = "demandeModificationId")
    @Mapping(source = "diplome.id", target = "diplomeId")
    @Mapping(source = "formation.id", target = "formationId")
    @Mapping(source = "agentDocument.id", target = "agentDocumentId")
    @Mapping(target = "url", ignore = true)
    StoredFileDto toDto(StoredFile entity);
}
