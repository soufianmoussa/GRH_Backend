package com.example.sirh.service.storage;

import com.example.sirh.dto.storage.StoredFileDto;
import com.example.sirh.enums.FileCategory;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LeaveDocumentService {

    StoredFileDto upload(Long demandeId, FileCategory category, MultipartFile file);

    List<StoredFileDto> getByDemande(Long demandeId);

    void delete(Long fileId);
}
