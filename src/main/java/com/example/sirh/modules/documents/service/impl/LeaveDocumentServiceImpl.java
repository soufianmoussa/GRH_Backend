package com.example.sirh.modules.documents.service.impl;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.documents.mapper.StoredFileMapper;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.LeaveDocumentService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveDocumentServiceImpl implements LeaveDocumentService {

    private static final Set<String> PDF_ONLY = Set.of("application/pdf");
    private static final Set<String> PDF_AND_IMAGES = Set.of(
            "application/pdf", "image/jpeg", "image/png"
    );
    private static final long MAX_5MB = 5 * 1024 * 1024;
    private static final long MAX_10MB = 10 * 1024 * 1024;

    private static final Map<FileCategory, Set<String>> ALLOWED_TYPES = Map.of(
            FileCategory.MEDICAL_CERTIFICATE, PDF_AND_IMAGES,
            FileCategory.LEAVE_JUSTIFICATION, PDF_ONLY,
            FileCategory.LEAVE_ATTACHMENT, PDF_AND_IMAGES
    );

    private static final Map<FileCategory, Long> MAX_SIZES = Map.of(
            FileCategory.MEDICAL_CERTIFICATE, MAX_5MB,
            FileCategory.LEAVE_JUSTIFICATION, MAX_10MB,
            FileCategory.LEAVE_ATTACHMENT, MAX_10MB
    );

    private final StoredFileRepository storedFileRepository;
    private final DemandeCongeRepository demandeCongeRepository;
    private final MinioStorageService minioStorageService;
    private final StoredFileMapper storedFileMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    private static final Set<com.example.sirh.modules.leave.enums.LeaveStatus> UPLOAD_ALLOWED_STATUSES = Set.of(
            com.example.sirh.modules.leave.enums.LeaveStatus.EN_ATTENTE,
            com.example.sirh.modules.leave.enums.LeaveStatus.APPROUVEE
    );

    @Override
    @Transactional
    public StoredFileDto upload(Long demandeId, FileCategory category, MultipartFile file) {
        DemandeCongeEntity demande = demandeCongeRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave request not found with id=" + demandeId));

        if (!UPLOAD_ALLOWED_STATUSES.contains(demande.getStatut())) {
            throw new BadRequestException(
                    "Impossible d'ajouter des documents à une demande avec le statut : " + demande.getStatut().name());
        }

        validate(file, category);

        minioStorageService.createBucketIfNotExists(bucketName);

        String objectName = "leave/" + demandeId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();

        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(category)
                .demandeConge(demande)
                .build();

        StoredFile saved = storedFileRepository.save(storedFile);

        StoredFileDto dto = storedFileMapper.toDto(saved);
        dto.setUrl(minioStorageService.getPresignedUrl(bucketName, objectName));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoredFileDto> getByDemande(Long demandeId) {
        return storedFileRepository.findByDemandeCongeId(demandeId).stream()
                .map(file -> {
                    StoredFileDto dto = storedFileMapper.toDto(file);
                    dto.setUrl(minioStorageService.getPresignedUrl(file.getBucketName(), file.getObjectName()));
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long fileId) {
        StoredFile storedFile = storedFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with id=" + fileId));

        if (storedFile.getDemandeConge() != null
                && storedFile.getDemandeConge().getStatut() != com.example.sirh.modules.leave.enums.LeaveStatus.EN_ATTENTE) {
            throw new BadRequestException(
                    "Impossible de supprimer un document d'une demande avec le statut : "
                            + storedFile.getDemandeConge().getStatut().name());
        }

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private void validate(MultipartFile file, FileCategory category) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        Set<String> allowedTypes = ALLOWED_TYPES.get(category);
        if (allowedTypes == null) {
            throw new BadRequestException("Invalid file category for leave document: " + category);
        }

        Long maxSize = MAX_SIZES.get(category);
        if (file.getSize() > maxSize) {
            throw new BadRequestException(
                    "File size exceeds maximum allowed size of " + (maxSize / (1024 * 1024)) + " MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new BadRequestException(
                    "Invalid file type for " + category + ". Allowed types: " + allowedTypes);
        }
    }
}
