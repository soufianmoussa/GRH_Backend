package com.example.sirh.modules.training.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.training.criteria.FormationCriteria;
import com.example.sirh.modules.training.dto.FormationCreateUpdateRequest;
import com.example.sirh.modules.training.dto.FormationDto;
import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.training.mapper.FormationMapper;
import com.example.sirh.modules.training.repository.FormationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.training.service.FormationService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.training.specification.FormationSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormationServiceImpl implements FormationService {

    private final FormationRepository repository;
    private final FormationMapper mapper;
    private final AgentRepository agentRepository;
    private final ISecurityScopeService securityScopeService;
    private final StoredFileRepository storedFileRepository;
    private final MinioStorageService minioStorageService;

    @Value("${minio.bucket}")
    private String bucketName;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB

    @Override
    public Page<FormationDto> findAll(FormationCriteria criteria, Pageable pageable) {
        Set<String> allowed = securityScopeService.allowedMatricules();
        if (allowed == null) {
            return repository.findAll(FormationSpecification.build(criteria), pageable)
                    .map(entity -> enrichWithCertificate(mapper.toDto(entity), entity.getId()));
        }
        return repository.findByAgent_MatriculeIn(allowed, pageable)
                .map(entity -> enrichWithCertificate(mapper.toDto(entity), entity.getId()));
    }

    @Override
    public FormationDto findById(Long id) {
        FormationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formation not found with id=" + id));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());
        return enrichWithCertificate(mapper.toDto(entity), id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FormationDto> findByMatricule(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            return List.of();
        }
        return repository.findByAgent_MatriculeOrderByDateDebutDesc(matricule)
                .stream()
                .map(entity -> enrichWithCertificate(mapper.toDto(entity), entity.getId()))
                .toList();
    }

    @Override
    @Transactional
    public FormationDto create(FormationCreateUpdateRequest request) {
        Agent agent = resolveTargetAgent(request.getAgentId());
        FormationEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        FormationEntity saved = repository.save(entity);
        return enrichWithCertificate(mapper.toDto(saved), saved.getId());
    }

    @Override
    @Transactional
    public FormationDto update(Long id, FormationCreateUpdateRequest request) {
        FormationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formation not found with id=" + id));

        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());
        mapper.updateEntityFromRequest(request, entity);
        FormationEntity saved = repository.save(entity);
        return enrichWithCertificate(mapper.toDto(saved), saved.getId());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FormationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formation not found with id=" + id));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        // Clean up associated certificate file from MinIO
        storedFileRepository.findByFormationId(id).ifPresent(file -> {
            minioStorageService.deleteFile(file.getBucketName(), file.getObjectName());
            storedFileRepository.delete(file);
        });
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public FormationDto uploadCertificate(Long formationId, MultipartFile file) {
        FormationEntity entity = repository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée avec l'id=" + formationId));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        validateFile(file);

        // Delete existing certificate if present
        storedFileRepository.findByFormationId(formationId).ifPresent(existing -> {
            minioStorageService.deleteFile(existing.getBucketName(), existing.getObjectName());
            storedFileRepository.delete(existing);
        });

        minioStorageService.createBucketIfNotExists(bucketName);

        String objectName = "formations/" + formationId + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.FORMATION_CERTIFICATE)
                .formation(entity)
                .build();

        storedFileRepository.save(storedFile);

        return enrichWithCertificate(mapper.toDto(entity), formationId);
    }

    @Override
    @Transactional
    public void deleteCertificate(Long formationId) {
        FormationEntity entity = repository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée avec l'id=" + formationId));
        securityScopeService.requireOwnershipByMatricule(entity.getAgent().getMatricule());

        StoredFile storedFile = storedFileRepository.findByFormationId(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun certificat trouvé pour la formation id=" + formationId));

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private Agent resolveCurrentAgent() {
        Long agentId = securityScopeService.currentAgentId();
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent non trouvé avec l'id=" + agentId));
    }

    /**
     * Resolves the agent that should own a new formation:
     *  - If the request carries an explicit {@code agentId}, use it (with a
     *    scope check — admins always pass, regular users only for their own
     *    agent or those within their perimeter).
     *  - Otherwise fall back to the currently authenticated user's agent
     *    (self-service path used by /me/onboarding).
     */
    private Agent resolveTargetAgent(Long requestedAgentId) {
        if (requestedAgentId != null) {
            securityScopeService.requireOwnershipByAgentId(requestedAgentId);
            return agentRepository.findById(requestedAgentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Agent non trouvé avec l'id=" + requestedAgentId));
        }
        return resolveCurrentAgent();
    }

    private FormationDto enrichWithCertificate(FormationDto dto, Long formationId) {
        storedFileRepository.findByFormationId(formationId).ifPresent(file -> {
            dto.setCertificateUrl(minioStorageService.getPresignedUrl(file.getBucketName(), file.getObjectName()));
            dto.setCertificateFileName(file.getOriginalFileName());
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
