package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.CoordonneesBancairesDto;
import com.example.sirh.modules.agent.dto.EnfantDto;
import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.entity.*;
import com.example.sirh.modules.agent.entity.DemandeModification;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.ocr.ExpectedField;
import com.example.sirh.modules.documents.ocr.OcrModel;
import com.example.sirh.modules.documents.ocr.StoredFileVerifier;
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
    private final StoredFileVerifier verifier;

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
        storedFile = storedFileRepository.save(storedFile);

        // Vérification OCR immédiate : l'administrateur trouve la demande déjà annotée.
        // Best-effort par construction (voir StoredFileVerifier) — une panne d'Azure ne doit
        // jamais empêcher l'agent de déposer sa demande.
        verifier.verifyAndStore(storedFile, OcrModel.READ, expectationsFor(demande, agent));

        return toDto(demande);
    }

    /**
     * Vérification OCR relancée manuellement par l'administrateur, quand la première analyse a
     * échoué ou que le document a été jugé illisible.
     */
    @Override
    @Transactional
    public DemandeModificationDto verifyDocument(Long demandeId) {
        DemandeModification demande = demandeModificationRepository.findById(demandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Demande introuvable id=" + demandeId));
        List<StoredFile> files = storedFileRepository.findByDemandeModificationId(demandeId);
        if (files.isEmpty()) {
            throw new BadRequestException("Cette demande ne comporte aucun document à analyser");
        }
        if (!verifier.isEnabled()) {
            throw new com.example.sirh.shared.exception.ServiceUnavailableException(
                    "La vérification OCR n'est pas configurée (endpoint ou clé Azure manquants). "
                            + "Contactez l'administrateur.");
        }
        List<ExpectedField> expectations = expectationsFor(demande, demande.getAgent());
        files.forEach(f -> verifier.verifyAndStore(f, OcrModel.READ, expectations));
        return toDto(demande);
    }

    /**
     * Ce que le document justificatif doit confirmer.
     *
     * <p>Point clé : on confronte le document à ce que l'agent <b>demande</b> (le payload), pas à
     * ce qui est déjà enregistré. C'est tout l'intérêt du contrôle — vérifier que l'attestation
     * porte bien le NOUVEAU RIB, et que l'acte de naissance correspond bien à l'enfant déclaré.</p>
     */
    private List<ExpectedField> expectationsFor(DemandeModification demande, Agent agent) {
        List<ExpectedField> expectations = new java.util.ArrayList<>();
        try {
            if (demande.getType() == TypeModification.BANCAIRE) {
                CoordonneesBancairesDto dto =
                        objectMapper.readValue(demande.getPayload(), CoordonneesBancairesDto.class);
                expectations.add(ExpectedField.text("rib", "RIB demandé", dto.getRib()));
                expectations.add(ExpectedField.text("iban", "IBAN demandé", dto.getIban()));
                expectations.add(ExpectedField.text("banque", "Banque", dto.getBanque()));
                expectations.add(ExpectedField.text("nom", "Nom du titulaire", agent.getNom()));
                expectations.add(ExpectedField.text("prenom", "Prénom du titulaire", agent.getPrenom()));
            } else if (demande.getType() == TypeModification.ENFANT) {
                EnfantDto dto = objectMapper.readValue(demande.getPayload(), EnfantDto.class);
                expectations.add(ExpectedField.text("enfantNom", "Nom de l'enfant", dto.getNom()));
                expectations.add(ExpectedField.text("enfantPrenom", "Prénom de l'enfant", dto.getPrenom()));
                expectations.add(ExpectedField.date("enfantDateNaissance", "Date de naissance",
                        dto.getDateNaissance()));
                expectations.add(ExpectedField.text("parentNom", "Nom du parent", agent.getNom()));
            }
        } catch (JsonProcessingException e) {
            // Le payload a déjà été validé à la soumission ; on n'échoue pas la vérification pour autant.
            log.warn("Payload illisible pour la demande id={} : rien à confronter", demande.getId());
        }
        return expectations;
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

    /** La colonne est un VARCHAR : une valeur inconnue ne doit pas casser la lecture de la demande. */
    private com.example.sirh.modules.documents.ocr.DocumentVerificationStatus parseVerificationStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return com.example.sirh.modules.documents.ocr.DocumentVerificationStatus.valueOf(raw);
        } catch (IllegalArgumentException ex) {
            return null;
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
                    .verificationStatus(parseVerificationStatus(f.getVerificationStatus()))
                    .verificationChecks(verifier.readChecks(f))
                    .verificationMessage(f.getVerificationMessage())
                    .verificationConfidence(f.getVerificationConfidence())
                    .verifiedAt(f.getVerifiedAt())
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
