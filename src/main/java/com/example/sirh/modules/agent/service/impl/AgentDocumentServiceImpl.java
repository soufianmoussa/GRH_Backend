package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.agent.dto.AgentDocumentCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.enums.AgentDocumentStatus;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentDocumentMapper;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.agent.service.AgentDocumentService;
import com.example.sirh.modules.documents.service.MinioStorageService;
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
public class AgentDocumentServiceImpl implements AgentDocumentService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/webp"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10 MB

    private final AgentDocumentRepository repository;
    private final AgentRepository agentRepository;
    private final StoredFileRepository storedFileRepository;
    private final MinioStorageService minioStorageService;
    private final AgentDocumentMapper mapper;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    @Transactional(readOnly = true)
    public List<AgentDocumentDto> findByAgentId(Long agentId) {
        return repository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .map(this::toDtoWithFile)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AgentDocumentDto findById(Long id) {
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));
        return toDtoWithFile(entity);
    }

    /**
     * Types métiers dont un agent ne possède qu'UN exemplaire. Pour ceux-ci, {@link #create}
     * est idempotent : si un document du même type existe déjà, on le réutilise au lieu d'insérer
     * une nouvelle ligne. Cela évite la duplication des documents (et des objets MinIO) lorsque la
     * couche appelante redéclenche une création (ex. carte d'état du composant d'upload périmé).
     */
    private static final Set<com.example.sirh.modules.agent.enums.AgentDocumentType> UNIQUE_PER_AGENT_TYPES = Set.of(
            com.example.sirh.modules.agent.enums.AgentDocumentType.CARTE_NATIONALE,
            com.example.sirh.modules.agent.enums.AgentDocumentType.PHOTO_PROFIL,
            com.example.sirh.modules.agent.enums.AgentDocumentType.ATTESTATION_RIB,
            com.example.sirh.modules.agent.enums.AgentDocumentType.ACTE_MARIAGE
    );

    @Override
    @Transactional
    public AgentDocumentDto create(AgentDocumentCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent non trouvé avec l'id=" + request.getAgentId()));

        validateDates(request);

        // Idempotence anti-doublon : on réutilise un document existant plutôt que d'en créer un nouveau.
        // Le fichier éventuel sera remplacé proprement via uploadFile (qui purge l'ancien objet MinIO).
        //  - Types uniques par agent (CIN, photo, RIB, acte de mariage) : identité = (agent, type).
        //  - Acte de naissance (un par enfant) : identité = (agent, type, description) où la description
        //    porte la clé de l'enfant (CIN ou "prénom nom"). Description vide => pas de dédup (cas générique).
        AgentDocumentEntity existing = findReusableDocument(agent.getId(), request);
        if (existing != null) {
            mapper.updateEntityFromRequest(request, existing);
            return toDtoWithFile(repository.save(existing));
        }

        AgentDocumentEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        AgentDocumentEntity saved = repository.save(entity);
        return toDtoWithFile(saved);
    }

    /**
     * Finds an existing document of the agent that the incoming create request should reuse
     * (anti-duplication), or {@code null} when a brand-new row is legitimate.
     */
    private AgentDocumentEntity findReusableDocument(Long agentId, AgentDocumentCreateUpdateRequest request) {
        var type = request.getDocumentType();
        if (type == null) {
            return null;
        }
        var candidates = repository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(d -> d.getDocumentType() == type);

        if (UNIQUE_PER_AGENT_TYPES.contains(type)) {
            return candidates.findFirst().orElse(null);
        }
        // Acte de naissance : dédup par enfant via la description (clé CIN ou "prénom nom").
        if (type == com.example.sirh.modules.agent.enums.AgentDocumentType.ACTE_NAISSANCE) {
            String key = request.getDescription() == null ? "" : request.getDescription().trim();
            if (key.isEmpty()) {
                return null; // pas de clé fiable -> on laisse créer (comportement générique)
            }
            return candidates
                    .filter(d -> key.equalsIgnoreCase(d.getDescription() == null ? "" : d.getDescription().trim()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    @Override
    @Transactional
    public AgentDocumentDto update(Long id, AgentDocumentCreateUpdateRequest request) {
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));

        validateDates(request);

        mapper.updateEntityFromRequest(request, entity);
        AgentDocumentEntity saved = repository.save(entity);
        return toDtoWithFile(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));

        storedFileRepository.findByAgentDocumentId(id).ifPresent(file -> {
            try {
                minioStorageService.deleteFile(file.getBucketName(), file.getObjectName());
            } catch (Exception e) {
                log.warn("Échec suppression MinIO pour document id={} ({})", id, file.getObjectName(), e);
            }
            storedFileRepository.delete(file);
        });

        repository.delete(entity);
    }

    @Override
    @Transactional
    public AgentDocumentDto uploadFile(Long id, MultipartFile file) {
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));

        validateFile(file);

        minioStorageService.createBucketIfNotExists(bucketName);

        String objectName = "agent-documents/" + entity.getAgent().getId()
                + "/" + id + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();

        // Upload new file first, then delete old one on success
        minioStorageService.uploadFile(bucketName, objectName, file);

        storedFileRepository.findByAgentDocumentId(id).ifPresent(existing -> {
            try {
                minioStorageService.deleteFile(existing.getBucketName(), existing.getObjectName());
            } catch (Exception e) {
                log.warn("Échec suppression ancien fichier agent_document id={}", id, e);
            }
            storedFileRepository.delete(existing);
        });

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.AGENT_DOCUMENT)
                .agent(entity.getAgent())
                .agentDocument(entity)
                .build();

        storedFileRepository.save(storedFile);

        // Replacing the file invalidates any previous review decision.
        entity.setStatus(AgentDocumentStatus.PENDING_REVIEW);
        entity.setReviewedBy(null);
        entity.setReviewedAt(null);
        entity.setRejectionReason(null);

        return toDtoWithFile(entity);
    }

    @Override
    @Transactional
    public AgentDocumentDto validate(Long id, String reviewerUsername) {
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));
        if (storedFileRepository.findByAgentDocumentId(id).isEmpty()) {
            throw new BadRequestException("Le document ne contient aucun fichier à valider");
        }
        entity.setStatus(AgentDocumentStatus.VALIDATED);
        entity.setReviewedBy(reviewerUsername);
        entity.setReviewedAt(LocalDateTime.now());
        entity.setRejectionReason(null);
        return toDtoWithFile(entity);
    }

    @Override
    @Transactional
    public AgentDocumentDto reject(Long id, String reason, String reviewerUsername) {
        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("Le motif du rejet est obligatoire");
        }
        AgentDocumentEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document non trouvé avec l'id=" + id));
        entity.setStatus(AgentDocumentStatus.REJECTED);
        entity.setReviewedBy(reviewerUsername);
        entity.setReviewedAt(LocalDateTime.now());
        entity.setRejectionReason(reason);
        return toDtoWithFile(entity);
    }

    @Override
    @Transactional
    public void deleteFile(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Document non trouvé avec l'id=" + id);
        }

        StoredFile storedFile = storedFileRepository.findByAgentDocumentId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun fichier attaché au document id=" + id));

        minioStorageService.deleteFile(storedFile.getBucketName(), storedFile.getObjectName());
        storedFileRepository.delete(storedFile);
    }

    private AgentDocumentDto toDtoWithFile(AgentDocumentEntity entity) {
        AgentDocumentDto dto = mapper.toDto(entity);
        storedFileRepository.findByAgentDocumentId(entity.getId()).ifPresent(file -> {
            dto.setFileName(file.getOriginalFileName());
            dto.setFileContentType(file.getContentType());
            dto.setFileSize(file.getSize());
            dto.setFileUrl(minioStorageService.getPresignedUrl(file.getBucketName(), file.getObjectName()));
        });
        return dto;
    }

    private void validateDates(AgentDocumentCreateUpdateRequest request) {
        if (request.getIssuedAt() != null && request.getExpiresAt() != null
                && request.getExpiresAt().isBefore(request.getIssuedAt())) {
            throw new BadRequestException(
                    "La date d'expiration ne peut pas être antérieure à la date d'émission");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("La taille du fichier dépasse la limite de 10 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé. Types acceptés : PDF, JPEG, PNG, WebP");
        }
    }
}
