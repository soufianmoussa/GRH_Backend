package com.example.sirh.modules.documents.service.impl;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.documents.mapper.StoredFileMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.documents.service.ProfilePictureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfilePictureServiceImpl implements ProfilePictureService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private final StoredFileRepository storedFileRepository;
    private final AgentRepository agentRepository;
    private final MinioStorageService minioStorageService;
    private final StoredFileMapper storedFileMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    @Transactional
    public StoredFileDto upload(Long agentId, MultipartFile file) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + agentId));

        validate(file);

        minioStorageService.createBucketIfNotExists(bucketName);

        String objectName = "profile-pictures/" + agentId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();

        // Upload new file first — old file is preserved if upload fails
        minioStorageService.uploadFile(bucketName, objectName, file);

        // Delete existing profile picture only after successful upload
        Optional<StoredFile> existing = storedFileRepository
                .findByAgentIdAndFileCategory(agentId, FileCategory.PROFILE_PICTURE);
        existing.ifPresent(oldFile -> {
            try {
                minioStorageService.deleteFile(oldFile.getBucketName(), oldFile.getObjectName());
            } catch (Exception e) {
                log.warn("Failed to delete old profile picture '{}' from MinIO, it will be orphaned",
                        oldFile.getObjectName(), e);
            }
            storedFileRepository.delete(oldFile);
        });

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.PROFILE_PICTURE)
                .agent(agent)
                .build();

        StoredFile saved = storedFileRepository.save(storedFile);

        StoredFileDto dto = storedFileMapper.toDto(saved);
        dto.setUrl(minioStorageService.getPresignedUrl(bucketName, objectName));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public StoredFileDto get(Long agentId) {
        StoredFile storedFile = storedFileRepository
                .findByAgentIdAndFileCategory(agentId, FileCategory.PROFILE_PICTURE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profile picture not found for agent with id=" + agentId));

        StoredFileDto dto = storedFileMapper.toDto(storedFile);
        dto.setUrl(minioStorageService.getPresignedUrl(storedFile.getBucketName(), storedFile.getObjectName()));
        return dto;
    }

    @Override
    @Transactional
    public void delete(Long agentId) {
        StoredFile storedFile = storedFileRepository
                .findByAgentIdAndFileCategory(agentId, FileCategory.PROFILE_PICTURE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profile picture not found for agent with id=" + agentId));

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("File size exceeds maximum allowed size of 5 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Invalid file type. Allowed types: JPEG, PNG, WebP");
        }
    }
}
