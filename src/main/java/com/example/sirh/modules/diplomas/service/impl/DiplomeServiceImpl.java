package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.DiplomeCriteria;
import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.diplomas.mapper.DiplomeMapper;
import com.example.sirh.modules.diplomas.repository.*;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.diplomas.service.DiplomeService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.diplomas.specification.DiplomeSpecification;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DiplomeServiceImpl implements DiplomeService {

    private final DiplomeRepository repository;
    private final DiplomeMapper mapper;

    private final NiveauDiplomeRepository niveauDiplomeRepository;
    private final EtablissementRepository etablissementRepository;
    private final SpecialiteRepository specialiteRepository;
    private final AgentRepository agentRepository;
    private final StoredFileRepository storedFileRepository;
    private final MinioStorageService minioStorageService;
    private final ISecurityScopeService securityScopeService;

    @Value("${minio.bucket}")
    private String bucketName;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB

    @Override
    public Page<DiplomeDto> findAll(DiplomeCriteria criteria, Pageable pageable) {
        if (!securityScopeService.isAdmin()) {
            criteria.setAllowedMatricules(securityScopeService.allowedMatricules());
        }
        return repository.findAll(DiplomeSpecification.build(criteria), pageable)
                .map(entity -> enrichWithScan(mapper.toDto(entity), entity.getId()));
    }

    @Override
    public DiplomeDto findById(Long id) {
        DiplomeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diplôme non trouvé avec l'id=" + id));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());
        return enrichWithScan(mapper.toDto(entity), id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiplomeDto> findByMatricule(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            return List.of();
        }
        return repository.findByAgent_MatriculeOrderByDateObtentionDesc(matricule)
                .stream()
                .map(entity -> enrichWithScan(mapper.toDto(entity), entity.getId()))
                .toList();
    }

    @Override
    @Transactional
    public DiplomeDto create(DiplomeCreateUpdateRequest request) {
        if (repository.existsByAgentIdAndNiveauIdAndSpecialiteId(request.getAgentId(), request.getNiveauId(), request.getSpecialiteId())) {
            throw new ConflictException("Ce diplôme existe déjà pour cet agent");
        }
        if (request.getMoyenne() != null && (request.getMoyenne().compareTo(new BigDecimal("10")) < 0 || request.getMoyenne().compareTo(new BigDecimal("20")) > 0)) {
            throw new BadRequestException("La moyenne doit être comprise entre 10 et 20");
        }
        DiplomeEntity entity = mapper.toEntity(request);
        assignAssociations(request, entity);
        DiplomeEntity saved = repository.save(entity);
        return enrichWithScan(mapper.toDto(saved), saved.getId());
    }

    @Override
    @Transactional
    public DiplomeDto update(Long id, DiplomeCreateUpdateRequest request) {
        DiplomeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diplôme non trouvé avec l'id=" + id));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        if (request.getMoyenne() != null && (request.getMoyenne().compareTo(new BigDecimal("10")) < 0 || request.getMoyenne().compareTo(new BigDecimal("20")) > 0)) {
            throw new BadRequestException("La moyenne doit être comprise entre 10 et 20");
        }

        mapper.updateEntityFromRequest(request, entity);
        assignAssociations(request, entity);
        DiplomeEntity saved = repository.save(entity);
        return enrichWithScan(mapper.toDto(saved), saved.getId());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        DiplomeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diplôme non trouvé avec l'id=" + id));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        // Clean up associated scan file from MinIO
        storedFileRepository.findByDiplomeId(id).ifPresent(file -> {
            minioStorageService.deleteFile(file.getBucketName(), file.getObjectName());
            storedFileRepository.delete(file);
        });
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public DiplomeDto uploadScan(Long diplomeId, MultipartFile file) {
        DiplomeEntity entity = repository.findById(diplomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Diplôme non trouvé avec l'id=" + diplomeId));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        validateFile(file);

        // Delete existing scan if present
        storedFileRepository.findByDiplomeId(diplomeId).ifPresent(existing -> {
            minioStorageService.deleteFile(existing.getBucketName(), existing.getObjectName());
            storedFileRepository.delete(existing);
        });

        minioStorageService.createBucketIfNotExists(bucketName);

        String objectName = "diplomes/" + diplomeId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.DIPLOME_SCAN)
                .diplome(entity)
                .build();

        storedFileRepository.save(storedFile);

        return enrichWithScan(mapper.toDto(entity), diplomeId);
    }

    @Override
    @Transactional
    public void deleteScan(Long diplomeId) {
        DiplomeEntity entity = repository.findById(diplomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Diplôme non trouvé avec l'id=" + diplomeId));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        StoredFile storedFile = storedFileRepository.findByDiplomeId(diplomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun scan trouvé pour le diplôme id=" + diplomeId));

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private void assignAssociations(DiplomeCreateUpdateRequest request, DiplomeEntity entity) {
        entity.setAgent(agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent non trouvé avec l'id=" + request.getAgentId())));

        if (request.getNiveauId() != null) {
            entity.setNiveau(niveauDiplomeRepository.findById(request.getNiveauId())
                    .orElseThrow(() -> new ResourceNotFoundException("Niveau de diplôme non trouvé avec l'id=" + request.getNiveauId())));
        } else {
            entity.setNiveau(null);
        }

        if (request.getEtablissementId() != null) {
            entity.setEtablissement(etablissementRepository.findById(request.getEtablissementId())
                    .orElseThrow(() -> new ResourceNotFoundException("Établissement non trouvé avec l'id=" + request.getEtablissementId())));
        } else {
            entity.setEtablissement(null);
        }

        if (request.getSpecialiteId() != null) {
            entity.setSpecialite(specialiteRepository.findById(request.getSpecialiteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Spécialité non trouvée avec l'id=" + request.getSpecialiteId())));
        } else {
            entity.setSpecialite(null);
        }
    }

    private DiplomeDto enrichWithScan(DiplomeDto dto, Long diplomeId) {
        storedFileRepository.findByDiplomeId(diplomeId).ifPresent(file -> {
            dto.setScanUrl(minioStorageService.getPresignedUrl(file.getBucketName(), file.getObjectName()));
            dto.setScanFileName(file.getOriginalFileName());
        });
        return dto;
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("La taille du fichier dépasse la limite de 10 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé. Types acceptés : PDF, JPEG, PNG");
        }
    }
}