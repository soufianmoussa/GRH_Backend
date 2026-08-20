package com.example.sirh.modules.documents.mapper;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.entity.StoredFile;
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
    @Mapping(source = "administrativeAct.id", target = "administrativeActId")
    @Mapping(target = "url", ignore = true)
    // Le détail de vérification est du JSON en base : il est désérialisé par le service appelant
    // (StoredFileVerifier), pas par MapStruct.
    @Mapping(target = "verificationChecks", ignore = true)
    StoredFileDto toDto(StoredFile entity);
}
