package com.example.sirh.modules.documents.service;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.enums.FileCategory;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LeaveDocumentService {

    StoredFileDto upload(Long demandeId, FileCategory category, MultipartFile file);

    List<StoredFileDto> getByDemande(Long demandeId);

    /**
     * Relance la vérification OCR d'un justificatif : confronte le document à l'identité de
     * l'agent et aux dates du congé. Verdict consultatif — la décision reste manuelle.
     */
    StoredFileDto verify(Long fileId);

    void delete(Long fileId);
}
