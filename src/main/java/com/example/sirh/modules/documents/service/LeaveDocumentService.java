package com.example.sirh.modules.documents.service;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.enums.FileCategory;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LeaveDocumentService {

    StoredFileDto upload(Long demandeId, FileCategory category, MultipartFile file);

    List<StoredFileDto> getByDemande(Long demandeId);

    void delete(Long fileId);
}
