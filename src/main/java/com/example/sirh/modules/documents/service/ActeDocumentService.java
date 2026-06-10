package com.example.sirh.modules.documents.service;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Gestion de la décision (PDF) attachée à un acte administratif.
 * Calqué sur {@link LeaveDocumentService}, réutilise MinIO + StoredFile.
 */
public interface ActeDocumentService {

    StoredFileDto upload(Long acteId, MultipartFile file);

    List<StoredFileDto> getByActe(Long acteId);

    void delete(Long fileId);
}
