package com.example.sirh.service.storage;

import com.example.sirh.dto.storage.StoredFileDto;
import org.springframework.web.multipart.MultipartFile;

public interface ProfilePictureService {

    StoredFileDto upload(Long agentId, MultipartFile file);

    StoredFileDto get(Long agentId);

    void delete(Long agentId);
}
