package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.service.AgentCreationService;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationService;
import com.example.sirh.modules.onboarding.service.OnboardingNotificationService;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import com.example.sirh.modules.onboarding.service.OnboardingStepService;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OnboardingServiceImpl implements OnboardingService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/webp"
    );
    private static final long MAX_SIZE = 10 * 1024 * 1024;

    private final OnboardingProcessRepository processRepository;
    private final OnboardingDocumentRepository documentRepository;
    private final StoredFileRepository storedFileRepository;
    private final AgentRepository agentRepository;
    private final AgentCreationService agentCreationService;
    private final MinioStorageService minioStorageService;
    private final OnboardingAuditService auditService;
    private final OnboardingDtoAssembler assembler;
    private final OnboardingStepService stepService;
    private final OnboardingInvitationService invitationService;
    private final OnboardingSubmissionValidator submissionValidator;
    private final OnboardingConfirmationEmailSender confirmationEmailSender;
    private final com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository invitationRepository;
    private final com.example.sirh.modules.organization.service.AffectationAgentPosteService affectationService;
    private final com.example.sirh.modules.organization.repository.PosteRepository posteRepository;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    @Transactional(readOnly = true)
    public Page<OnboardingDetailDto> findAll(Pageable pageable) {
        return processRepository.findAll(pageable).map(assembler::toDetail);
    }

    @Override
    @Transactional(readOnly = true)
    public OnboardingDetailDto findById(Long id) {
        return assembler.toDetail(findProcess(id));
    }

    @Override
    @Transactional(readOnly = true)
    public OnboardingDetailDto findMine(User currentUser) {
        Long agentId = currentAgentId(currentUser);
        OnboardingProcess process = processRepository.findByAgent_Id(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding introuvable pour cet agent"));
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto startAssisted(Long id, User currentUser) {
        OnboardingProcess process = findProcess(id);
        requireEditable(process);
        process.setCompletionMode(OnboardingCompletionMode.ASSISTED);
        if (process.getStatus() == OnboardingStatus.PROFILE_INCOMPLETE) {
            process.setStatus(OnboardingStatus.IN_PROGRESS);
        }
        auditService.log(process, currentUser, "START_ASSISTED", null);
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto updateProfileAssisted(Long id, AgentCreateRequest request, User currentUser) {
        OnboardingProcess process = findProcess(id);
        if (process.getCompletionMode() != OnboardingCompletionMode.ASSISTED) {
            throw new BadRequestException("Le mode assiste doit etre demarre avant la completion RH");
        }
        requireEditable(process);
        agentCreationService.updateFull(process.getAgent().getId(), request);
        markInProgress(process, currentUser, "ASSISTED_PROFILE_UPDATE");
        stepService.markCompleted(process, OnboardingStepType.PROFILE, currentUser);
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto updateMyProfile(AgentCreateRequest request, User currentUser) {
        OnboardingProcess process = findMyProcess(currentUser);
        requireEditable(process);
        agentCreationService.updateFull(process.getAgent().getId(), request);
        markInProgress(process, currentUser, "SELF_PROFILE_UPDATE");
        stepService.markCompleted(process, OnboardingStepType.PROFILE, currentUser);
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto submit(Long id, User currentUser) {
        OnboardingProcess process = findProcess(id);
        submitProcess(process, currentUser, "ADMIN_SUBMIT");
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto submitMine(User currentUser) {
        OnboardingProcess process = findMyProcess(currentUser);
        submitProcess(process, currentUser, "SELF_SUBMIT");
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto validateDocument(Long onboardingId, Long documentId, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        requireSubmittedForReview(process);
        OnboardingDocument document = findDocument(process, documentId);
        if (document.getStoredFile() == null) {
            throw new BadRequestException("Le document ne contient aucun fichier a valider");
        }
        document.setStatus(OnboardingDocumentStatus.VALIDATED);
        document.setReviewedBy(currentUser);
        document.setReviewedAt(LocalDateTime.now());
        document.setRejectionReason(null);
        auditService.log(process, currentUser, "DOCUMENT_VALIDATE", "{\"documentId\":" + documentId + "}");
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto rejectDocument(Long onboardingId, Long documentId, String reason, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        requireSubmittedForReview(process);
        OnboardingDocument document = findDocument(process, documentId);
        document.setStatus(OnboardingDocumentStatus.REJECTED);
        document.setReviewedBy(currentUser);
        document.setReviewedAt(LocalDateTime.now());
        document.setRejectionReason(reason);
        auditService.log(process, currentUser, "DOCUMENT_REJECT", "{\"documentId\":" + documentId + "}");
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto uploadDocument(Long onboardingId, Long documentId, MultipartFile file, User currentUser) {
        OnboardingProcess process = findProcess(onboardingId);
        OnboardingDocument document = findDocument(process, documentId);
        uploadFile(document, file, currentUser);
        auditService.log(process, currentUser, "DOCUMENT_UPLOAD", "{\"documentId\":" + documentId + "}");
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto uploadMyDocument(Long documentId, MultipartFile file, User currentUser) {
        OnboardingProcess process = findMyProcess(currentUser);
        requireEditable(process);
        OnboardingDocument document = findDocument(process, documentId);
        uploadFile(document, file, currentUser);
        markInProgress(process, currentUser, "SELF_DOCUMENT_UPLOAD");
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        return assembler.toDetail(process);
    }

    @Override
    @Transactional
    public OnboardingDetailDto validateOnboarding(Long id, User currentUser) {
        OnboardingProcess process = findProcess(id);
        if (process.getStatus() != OnboardingStatus.PENDING_VALIDATION) {
            throw new BadRequestException("Le dossier doit etre soumis avant validation");
        }
        if (process.getAgent().getStatus() != AgentStatus.PENDING_VALIDATION) {
            throw new BadRequestException("L'agent doit etre en attente de validation avant activation");
        }
        if (documentRepository.existsByProcess_IdAndRequiredTrueAndStatusNot(id, OnboardingDocumentStatus.VALIDATED)) {
            throw new BadRequestException("Tous les documents obligatoires doivent etre valides");
        }
        Agent agent = process.getAgent();
        // Affectation automatique au poste choisi à l'invitation. En cas de problème (poste supprimé,
        // archivé ou déjà occupé), on lève une erreur : la transaction est annulée -> la validation est
        // bloquée tant que l'Admin n'a pas corrigé le poste. (À placer avant les mutations d'état.)
        assignInitialPoste(process, agent, currentUser);
        agent.setStatus(AgentStatus.ACTIVE);
        agentRepository.save(agent);

        process.setStatus(OnboardingStatus.VALIDATED);
        process.setValidatedBy(currentUser);
        process.setValidatedAt(LocalDateTime.now());
        process.setRejectionReason(null);
        stepService.markCompleted(process, OnboardingStepType.VALIDATION, currentUser);
        auditService.log(process, currentUser, "ONBOARDING_VALIDATE", null);
        // Validation réussie : on prévient l'agent que son espace est prêt. Best-effort (n'annule jamais
        // la validation). Les re-validations sont impossibles (garde PENDING_VALIDATION ci-dessus) -> pas de doublon.
        notifyAgentAccountReady(process);
        return assembler.toDetail(process);
    }

    /**
     * Crée l'affectation de l'agent au poste prévu lors de l'invitation (poste + unité via le poste,
     * + entrée d'historique). Lève une erreur explicite si le poste a été supprimé, archivé ou est
     * déjà occupé, afin de bloquer la validation et inviter l'Admin à choisir un autre poste.
     */
    private void assignInitialPoste(OnboardingProcess process, Agent agent, User actor) {
        if (process.getPoste() == null) {
            return; // Aucun poste prévu à l'invitation : rien à affecter (flux historique).
        }
        Long posteId = process.getPoste().getId();
        var poste = posteRepository.findById(posteId)
                .orElseThrow(() -> new BadRequestException(
                        "Le poste prevu pour cet agent n'existe plus. Veuillez selectionner un nouveau poste avant de valider."));
        if (poste.getDateArchive() != null) {
            throw new BadRequestException(
                    "Le poste prevu (" + poste.getLibelleDuPoste() + ") est archive/inactif. "
                            + "Veuillez selectionner un autre poste avant de valider.");
        }
        // Délègue au service d'affectation : gère l'historique et refuse un poste déjà occupé
        // (ConflictException sur chevauchement) -> la validation est alors bloquée.
        affectationService.create(com.example.sirh.modules.organization.dto.AffectationAgentPosteCreateRequest.builder()
                .agentId(agent.getId())
                .posteId(posteId)
                .dateDebut(java.time.LocalDate.now())
                .motif("Affectation initiale (onboarding)")
                .build());
        auditService.log(process, actor, "ONBOARDING_POSTE_ASSIGNED",
                "{\"posteId\":" + posteId + "}");
    }

    /** Resolves the agent's email (account username) and sends the "account ready" confirmation. */
    private void notifyAgentAccountReady(OnboardingProcess process) {
        String email = invitationRepository.findFirstByProcess_IdOrderByCreatedAtDesc(process.getId())
                .map(inv -> inv.getUser() != null ? inv.getUser().getUsername() : null)
                .orElse(null);
        Agent agent = process.getAgent();
        String agentName = ((agent.getPrenom() == null ? "" : agent.getPrenom()) + " "
                + (agent.getNom() == null ? "" : agent.getNom())).trim();
        confirmationEmailSender.sendAccountReady(email, agentName);
    }

    @Override
    @Transactional
    public OnboardingDetailDto rejectOnboarding(Long id, String reason, User currentUser) {
        OnboardingProcess process = findProcess(id);
        if (process.getStatus() != OnboardingStatus.PENDING_VALIDATION) {
            throw new BadRequestException("Seul un dossier soumis peut etre rejete");
        }
        process.setStatus(OnboardingStatus.REJECTED);
        process.setRejectedBy(currentUser);
        process.setRejectedAt(LocalDateTime.now());
        process.setRejectionReason(reason);
        process.getAgent().setStatus(AgentStatus.REJECTED);
        // The DOCUMENTS/REVIEW/VALIDATION steps are no longer complete: the agent must address feedback
        // and resubmit. Reset them and recompute currentStep so progressPercent reflects reality.
        stepService.markPending(process, OnboardingStepType.DOCUMENTS);
        stepService.markPending(process, OnboardingStepType.REVIEW);
        stepService.markPending(process, OnboardingStepType.VALIDATION);
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        stepService.refreshCurrentStep(process);
        auditService.log(process, currentUser, "ONBOARDING_REJECT", "{\"reason\":\"" + sanitize(reason) + "\"}");
        return assembler.toDetail(process);
    }

    private void submitProcess(OnboardingProcess process, User currentUser, String action) {
        requireEditable(process);
        // Source de vérité unique de complétude (photo, scan CIN, RIB, diplôme avec scan, conjoint +
        // acte de mariage si marié, un acte de naissance par enfant). Lève une erreur listant les manques.
        submissionValidator.validate(process);
        // Le dossier est complet : on reflète les fichiers AgentDocument dans des lignes OnboardingDocument
        // afin que la revue admin (validateOnboarding) porte sur les vrais fichiers, pas seulement le CIN.
        submissionValidator.syncOnboardingDocuments(process, currentUser);
        // A required document that was rejected by the admin must be re-uploaded before re-submission.
        if (documentRepository.existsByProcess_IdAndRequiredTrueAndStatus(
                process.getId(), OnboardingDocumentStatus.REJECTED)) {
            throw new BadRequestException("Certains documents obligatoires ont ete rejetes et doivent etre remplaces avant soumission");
        }
        process.setStatus(OnboardingStatus.PENDING_VALIDATION);
        process.setSubmittedBy(currentUser);
        process.setSubmittedAt(LocalDateTime.now());
        process.getAgent().setStatus(AgentStatus.PENDING_VALIDATION);
        stepService.markCompleted(process, OnboardingStepType.DOCUMENTS, currentUser);
        stepService.markCompleted(process, OnboardingStepType.REVIEW, currentUser);
        stepService.markInProgress(process, OnboardingStepType.VALIDATION);
        auditService.log(process, currentUser, action, null);
        // In assisted mode the admin filled the form on the agent's behalf; the initial invitation
        // may have expired by the time submission happens. Issue a fresh one so the agent can set
        // their password and reach the account.
        if (process.getCompletionMode() == OnboardingCompletionMode.ASSISTED) {
            try {
                invitationService.resendInvitation(process.getId(), currentUser);
            } catch (Exception ex) {
                log.warn("Echec envoi invitation post-submit pour onboarding id={}", process.getId(), ex);
            }
        }
    }

    private void requireEditable(OnboardingProcess process) {
        if (process.getStatus() == OnboardingStatus.PENDING_VALIDATION
                || process.getStatus() == OnboardingStatus.VALIDATED
                || process.getStatus() == OnboardingStatus.ACTIVE
                || process.getStatus() == OnboardingStatus.REJECTED) {
            throw new BadRequestException("Le dossier onboarding n'est plus modifiable dans son etat actuel");
        }
    }

    private void requireSubmittedForReview(OnboardingProcess process) {
        if (process.getStatus() != OnboardingStatus.PENDING_VALIDATION) {
            throw new BadRequestException("Le dossier doit etre soumis avant revue des documents");
        }
    }

    private void markInProgress(OnboardingProcess process, User currentUser, String action) {
        if (process.getStatus() == OnboardingStatus.PROFILE_INCOMPLETE) {
            process.setStatus(OnboardingStatus.IN_PROGRESS);
        }
        auditService.log(process, currentUser, action, null);
    }

    private void uploadFile(OnboardingDocument document, MultipartFile file, User currentUser) {
        validateFile(file);
        minioStorageService.createBucketIfNotExists(bucketName);
        String objectName = "onboarding-documents/" + document.getAgent().getId()
                + "/" + document.getId() + "/" + UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioStorageService.uploadFile(bucketName, objectName, file);

        StoredFile oldFile = document.getStoredFile();
        if (oldFile != null) {
            try {
                minioStorageService.deleteFile(oldFile.getBucketName(), oldFile.getObjectName());
            } catch (Exception ex) {
                log.warn("Echec suppression ancien fichier onboarding_document id={}", document.getId(), ex);
            }
            storedFileRepository.delete(oldFile);
        }

        StoredFile storedFile = StoredFile.builder()
                .objectName(objectName)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .size(file.getSize())
                .bucketName(bucketName)
                .uploadedAt(LocalDateTime.now())
                .fileCategory(FileCategory.AGENT_DOCUMENT)
                .agent(document.getAgent())
                .build();
        storedFile = storedFileRepository.save(storedFile);

        document.setStoredFile(storedFile);
        document.setUploadedBy(currentUser);
        document.setUploadedAt(LocalDateTime.now());
        document.setStatus(OnboardingDocumentStatus.PENDING_REVIEW);
        document.setReviewedBy(null);
        document.setReviewedAt(null);
        document.setRejectionReason(null);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("La taille du fichier depasse la limite de 10 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Type de fichier non autorise. Types acceptes : PDF, JPEG, PNG, WebP");
        }
    }

    private OnboardingProcess findProcess(Long id) {
        return processRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding introuvable id=" + id));
    }

    private OnboardingProcess findMyProcess(User currentUser) {
        return processRepository.findByAgent_Id(currentAgentId(currentUser))
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding introuvable pour cet agent"));
    }

    private OnboardingDocument findDocument(OnboardingProcess process, Long documentId) {
        OnboardingDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document onboarding introuvable id=" + documentId));
        if (!document.getProcess().getId().equals(process.getId())) {
            throw new ForbiddenScopeException("Document hors du dossier onboarding");
        }
        return document;
    }

    private Long currentAgentId(User currentUser) {
        if (currentUser == null || currentUser.getAgent() == null) {
            throw new ForbiddenScopeException("Aucun agent associe a cet utilisateur");
        }
        return currentUser.getAgent().getId();
    }

    private String sanitize(String value) {
        return value == null ? "" : value.replace("\"", "'");
    }
}
