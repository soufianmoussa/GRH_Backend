package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.CoordonneesBancairesDto;
import com.example.sirh.modules.agent.dto.EnfantDto;
import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.entity.*;
import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.agent.enums.*;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentSubEntitiesMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesBancairesRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.modules.agent.repository.DemandeModificationRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.agent.service.DemandeModificationService;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemandeModificationServiceImpl implements DemandeModificationService {

    private final DemandeModificationRepository demandeModificationRepository;
    private final AgentRepository agentRepository;
    private final StoredFileRepository storedFileRepository;
    private final CoordonneesBancairesRepository coordonneesBancairesRepository;
    private final EnfantRepository enfantRepository;
    private final AgentSubEntitiesMapper subMapper;
    private final MinioStorageService minioStorageService;
    private final ISecurityScopeService scopeService;
    private final ObjectMapper objectMapper;

    @Value("${minio.bucket}")
    private String bucketName;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final java.util.Set<String> ALLOWED_TYPES = java.util.Set.of(
            "application/pdf", "image/jpeg", "image/png", "image/webp"
    );

    // =========================================================================
    // SUBMIT (Agent)
    // =========================================================================
    @Override
    @Transactional
    public DemandeModificationDto submit(TypeModification type, String payload, MultipartFile file) {
        Long agentId = scopeService.currentAgentId();
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable"));

        // Block duplicate pending requests of the same type
        if (demandeModificationRepository.existsByAgentIdAndTypeAndStatut(agentId, type, StatutModification.EN_ATTENTE)) {
            throw new BadRequestException(
                    "Vous avez deja une demande de type " + type + " en attente de traitement");
        }

        // Validate file
        FileCategory fileCategory = type == TypeModification.BANCAIRE
                ? FileCategory.ATTESTATION_RIB
                : FileCategory.CERTIFICAT_NAISSANCE;
        validateFile(file, fileCategory);

        // Validate payload JSON
        validatePayload(type, payload);

        // Persist the demande
        DemandeModification demande = DemandeModification.builder()
                .agent(agent)
                .type(type)
                .statut(StatutModification.EN_ATTENTE)
                .payload(payload)
                .dateCreation(LocalDateTime.now())
                .build();
        demande = demandeModificationRepository.save(demande);

        // Upload file to MinIO and persist StoredFile
        minioStorageService.createBucketIfNotExists(bucketName);
        String objectName = "demandes-modification/" + demande.getId() + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(fileCategory)
                .agent(agent)
                .demandeModification(demande)
                .build();
        storedFileRepository.save(storedFile);

        return toDto(demande);
    }

    // =========================================================================
    // APPROVE (Admin)
    // =========================================================================
    @Override
    @Transactional
    public DemandeModificationDto approve(Long demandeId, String commentaire) {
        DemandeModification demande = demandeModificationRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande introuvable id=" + demandeId));

        if (demande.getStatut() != StatutModification.EN_ATTENTE) {
            throw new BadRequestException("Cette demande a deja ete traitee");
        }

        // Apply the changes
        applyChanges(demande);

        demande.setStatut(StatutModification.APPROUVEE);
        demande.setDateTraitement(LocalDateTime.now());
        demande.setTraitePar(scopeService.currentUser().getUsername());
        demande.setCommentaireAdmin(commentaire);

        return toDto(demande);
    }

    // =========================================================================
    // REJECT (Admin)
    // =========================================================================
    @Override
    @Transactional
    public DemandeModificationDto reject(Long demandeId, String commentaire) {
        DemandeModification demande = demandeModificationRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande introuvable id=" + demandeId));

        if (demande.getStatut() != StatutModification.EN_ATTENTE) {
            throw new BadRequestException("Cette demande a deja ete traitee");
        }

        demande.setStatut(StatutModification.REJETEE);
        demande.setDateTraitement(LocalDateTime.now());
        demande.setTraitePar(scopeService.currentUser().getUsername());
        demande.setCommentaireAdmin(commentaire);

        return toDto(demande);
    }

    // =========================================================================
    // QUERIES
    // =========================================================================
    @Override
    @Transactional(readOnly = true)
    public List<DemandeModificationDto> findByCurrentAgent() {
        Long agentId = scopeService.currentAgentId();
        return demandeModificationRepository.findByAgentIdOrderByDateCreationDesc(agentId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeModificationDto> findPending() {
        return demandeModificationRepository.findByStatutOrderByDateCreationAsc(StatutModification.EN_ATTENTE)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeModificationDto> findAll() {
        return demandeModificationRepository.findAllByOrderByDateCreationDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DemandeModificationDto findById(Long id) {
        DemandeModification demande = demandeModificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande introuvable id=" + id));
        return toDto(demande);
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================
    private void applyChanges(DemandeModification demande) {
        try {
            if (demande.getType() == TypeModification.BANCAIRE) {
                CoordonneesBancairesDto dto = objectMapper.readValue(demande.getPayload(), CoordonneesBancairesDto.class);
                CoordonneesBancaires cb = coordonneesBancairesRepository.findByAgent_Id(demande.getAgent().getId())
                        .orElseGet(CoordonneesBancaires::new);
                subMapper.update(dto, cb);
                cb.setAgent(demande.getAgent());
                coordonneesBancairesRepository.save(cb);
            } else if (demande.getType() == TypeModification.ENFANT) {
                EnfantDto dto = objectMapper.readValue(demande.getPayload(), EnfantDto.class);
                Enfant enfant = subMapper.toEntity(dto);
                enfant.setId(null);
                enfant.setAgent(demande.getAgent());
                enfantRepository.save(enfant);
            }
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Impossible de lire le payload JSON : " + e.getMessage());
        }
    }

    private void validateFile(MultipartFile file, FileCategory category) {
        if (file == null || file.isEmpty()) {
            String docName = category == FileCategory.ATTESTATION_RIB ? "attestation de RIB" : "certificat de naissance";
            throw new BadRequestException("Le document (" + docName + ") est obligatoire");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("La taille du fichier ne doit pas depasser 10 Mo");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorise. Types acceptes : PDF, JPEG, PNG, WebP");
        }
    }

    private void validatePayload(TypeModification type, String payload) {
        if (payload == null || payload.isBlank()) {
            throw new BadRequestException("Le payload JSON est obligatoire");
        }
        try {
            if (type == TypeModification.BANCAIRE) {
                objectMapper.readValue(payload, CoordonneesBancairesDto.class);
            } else {
                objectMapper.readValue(payload, EnfantDto.class);
            }
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Payload JSON invalide : " + e.getMessage());
        }
    }

    private DemandeModificationDto toDto(DemandeModification entity) {
        Agent agent = entity.getAgent();
        List<StoredFile> files = storedFileRepository.findByDemandeModificationId(entity.getId());

        List<DemandeModificationDto.DocumentInfo> docs = files.stream().map(f -> {
            String url;
            try {
                url = minioStorageService.getPresignedUrl(f.getBucketName(), f.getObjectName());
            } catch (Exception e) {
                url = null;
            }
            return DemandeModificationDto.DocumentInfo.builder()
                    .id(f.getId())
                    .originalFileName(f.getOriginalFileName())
                    .contentType(f.getContentType())
                    .size(f.getSize())
                    .url(url)
                    .fileCategory(f.getFileCategory())
                    .build();
        }).collect(Collectors.toList());

        return DemandeModificationDto.builder()
                .id(entity.getId())
                .agentId(agent.getId())
                .agentNom(agent.getNom())
                .agentPrenom(agent.getPrenom())
                .agentMatricule(agent.getMatricule())
                .type(entity.getType())
                .statut(entity.getStatut())
                .payload(entity.getPayload())
                .dateCreation(entity.getDateCreation())
                .dateTraitement(entity.getDateTraitement())
                .traitePar(entity.getTraitePar())
                .commentaireAdmin(entity.getCommentaireAdmin())
                .documents(docs)
                .build();
    }
}
