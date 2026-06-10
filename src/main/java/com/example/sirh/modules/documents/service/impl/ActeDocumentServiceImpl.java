package com.example.sirh.modules.documents.service.impl;

import com.example.sirh.modules.career.entity.AdministrativeAct;
import com.example.sirh.modules.career.repository.AdministrativeActRepository;
import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.mapper.StoredFileMapper;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.ActeDocumentService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActeDocumentServiceImpl implements ActeDocumentService {

    private static final Set<String> PDF_ONLY = Set.of("application/pdf");
    private static final long MAX_10MB = 10 * 1024 * 1024;

    private final StoredFileRepository storedFileRepository;
    private final AdministrativeActRepository acteRepository;
    private final MinioStorageService minioStorageService;
    private final StoredFileMapper storedFileMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    @Transactional
    public StoredFileDto upload(Long acteId, MultipartFile file) {
        AdministrativeAct acte = acteRepository.findById(acteId)
                .orElseThrow(() -> new ResourceNotFoundException("Acte introuvable avec l'id " + acteId));

        if (acte.getStatus().isTerminal()) {
            throw new BadRequestException(
                    "Impossible d'attacher une décision à un acte au statut : " + acte.getStatus().name());
        }

        validate(file);

        minioStorageService.createBucketIfNotExists(bucketName);
        String objectName = "actes/" + acteId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.DECISION_ACTE)
                .administrativeAct(acte)
                .build();

        StoredFile saved = storedFileRepository.save(storedFile);
        StoredFileDto dto = storedFileMapper.toDto(saved);
        dto.setUrl(minioStorageService.getPresignedUrl(bucketName, objectName));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoredFileDto> getByActe(Long acteId) {
        return storedFileRepository.findByAdministrativeActId(acteId).stream()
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
                .orElseThrow(() -> new ResourceNotFoundException("Document introuvable avec l'id " + fileId));

        if (storedFile.getAdministrativeAct() != null
                && storedFile.getAdministrativeAct().getStatus().isTerminal()) {
            throw new BadRequestException(
                    "Impossible de supprimer la décision d'un acte au statut : "
                            + storedFile.getAdministrativeAct().getStatus().name());
        }

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide.");
        }
        if (file.getSize() > MAX_10MB) {
            throw new BadRequestException("La taille du fichier dépasse la limite de 10 Mo.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !PDF_ONLY.contains(contentType)) {
            throw new BadRequestException("Seuls les fichiers PDF sont autorisés pour une décision.");
        }
    }
}
