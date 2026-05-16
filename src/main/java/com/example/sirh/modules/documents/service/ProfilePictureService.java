package com.example.sirh.modules.documents.service;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import org.springframework.web.multipart.MultipartFile;

public interface ProfilePictureService {

    StoredFileDto upload(Long agentId, MultipartFile file);

    StoredFileDto get(Long agentId);

    void delete(Long agentId);
}
