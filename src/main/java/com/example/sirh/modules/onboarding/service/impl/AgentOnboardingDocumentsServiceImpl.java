package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.dto.AgentDocumentCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.AgentDocumentDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.service.AgentDocumentService;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.diplomas.service.DiplomeService;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.onboarding.dto.OnboardingCinRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDiplomeRequest;
import com.example.sirh.modules.onboarding.dto.OnboardingDocumentsBundleDto;
import com.example.sirh.modules.onboarding.dto.OnboardingFormationRequest;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.service.AgentOnboardingDocumentsService;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import com.example.sirh.modules.onboarding.service.OnboardingStepService;
import com.example.sirh.modules.training.dto.FormationCreateUpdateRequest;
import com.example.sirh.modules.training.dto.FormationDto;
import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.training.repository.FormationRepository;
import com.example.sirh.modules.training.service.FormationService;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ForbiddenScopeException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentOnboardingDocumentsServiceImpl implements AgentOnboardingDocumentsService {

    private final OnboardingProcessRepository processRepository;
    private final OnboardingDocumentRepository onboardingDocumentRepository;
    private final AgentRepository agentRepository;
    private final AgentDocumentRepository agentDocumentRepository;
    private final AgentDocumentService agentDocumentService;
    private final DiplomeRepository diplomeRepository;
    private final DiplomeService diplomeService;
    private final FormationRepository formationRepository;
    private final FormationService formationService;
    private final StoredFileRepository storedFileRepository;
    private final OnboardingStepService stepService;
    private final OnboardingAuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public OnboardingDocumentsBundleDto getMyBundle(User currentUser) {
        Long agentId = currentAgentId(currentUser);
        Agent agent = requireAgent(agentId);
        AgentDocumentDto cin = findCinDto(agentId);
        List<DiplomeDto> diplomes = diplomeService.findByMatricule(agent.getMatricule());
        List<FormationDto> formations = formationService.findByMatricule(agent.getMatricule());
        return OnboardingDocumentsBundleDto.builder()
                .cin(cin)
                .diplomes(diplomes)
                .formations(formations)
                .build();
    }

    @Override
    @Transactional
    public AgentDocumentDto saveMyCin(OnboardingCinRequest request, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        Long agentId = process.getAgent().getId();

        Agent agent = process.getAgent();
        agent.setCin(request.getNumero());

        AgentDocumentEntity existing = findExistingCinEntity(agentId);
        AgentDocumentCreateUpdateRequest payload = AgentDocumentCreateUpdateRequest.builder()
                .agentId(agentId)
                .documentType(AgentDocumentType.CARTE_NATIONALE)
                .title("Carte Nationale d'Identite " + request.getNumero())
                .description(request.getLieuDelivrance())
                .issuedAt(request.getDateDelivrance())
                .expiresAt(request.getDateExpiration())
                .build();

        AgentDocumentDto saved = (existing == null)
                ? agentDocumentService.create(payload)
                : agentDocumentService.update(existing.getId(), payload);

        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_CIN_SAVE", null);
        return saved;
    }

    @Override
    @Transactional
    public AgentDocumentDto uploadMyCinScan(MultipartFile file, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        Long agentId = process.getAgent().getId();
        AgentDocumentEntity cin = findExistingCinEntity(agentId);
        if (cin == null) {
            throw new BadRequestException("Veuillez d'abord enregistrer les informations de la CIN");
        }
        AgentDocumentDto dto = agentDocumentService.uploadFile(cin.getId(), file);

        linkSeededOnboardingCinDocument(process, currentUser);

        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_CIN_SCAN_UPLOAD", null);
        return dto;
    }

    @Override
    @Transactional
    public DiplomeDto createMyDiplome(OnboardingDiplomeRequest request, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        DiplomeCreateUpdateRequest payload = toDiplomePayload(request, process.getAgent().getId());
        DiplomeDto saved = diplomeService.create(payload);
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_DIPLOME_CREATE",
                "{\"diplomeId\":" + saved.getId() + "}");
        return saved;
    }

    @Override
    @Transactional
    public DiplomeDto updateMyDiplome(Long diplomeId, OnboardingDiplomeRequest request, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireDiplomeOwnership(diplomeId, process.getAgent().getId());
        DiplomeCreateUpdateRequest payload = toDiplomePayload(request, process.getAgent().getId());
        DiplomeDto saved = diplomeService.update(diplomeId, payload);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_DIPLOME_UPDATE",
                "{\"diplomeId\":" + diplomeId + "}");
        return saved;
    }

    @Override
    @Transactional
    public DiplomeDto uploadMyDiplomeScan(Long diplomeId, MultipartFile file, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireDiplomeOwnership(diplomeId, process.getAgent().getId());
        DiplomeDto dto = diplomeService.uploadScan(diplomeId, file);
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_DIPLOME_SCAN_UPLOAD",
                "{\"diplomeId\":" + diplomeId + "}");
        return dto;
    }

    @Override
    @Transactional
    public void deleteMyDiplome(Long diplomeId, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireDiplomeOwnership(diplomeId, process.getAgent().getId());
        diplomeService.delete(diplomeId);
        auditService.log(process, currentUser, "SELF_DIPLOME_DELETE",
                "{\"diplomeId\":" + diplomeId + "}");
    }

    @Override
    @Transactional
    public FormationDto createMyFormation(OnboardingFormationRequest request, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        FormationDto saved = formationService.create(toFormationPayload(request));
        stepService.markInProgress(process, OnboardingStepType.DOCUMENTS);
        bumpStatus(process);
        auditService.log(process, currentUser, "SELF_FORMATION_CREATE",
                "{\"formationId\":" + saved.getId() + "}");
        return saved;
    }

    @Override
    @Transactional
    public FormationDto updateMyFormation(Long formationId, OnboardingFormationRequest request, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireFormationOwnership(formationId, process.getAgent().getId());
        FormationDto saved = formationService.update(formationId, toFormationPayload(request));
        auditService.log(process, currentUser, "SELF_FORMATION_UPDATE",
                "{\"formationId\":" + formationId + "}");
        return saved;
    }

    @Override
    @Transactional
    public FormationDto uploadMyFormationCertificate(Long formationId, MultipartFile file, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireFormationOwnership(formationId, process.getAgent().getId());
        FormationDto dto = formationService.uploadCertificate(formationId, file);
        auditService.log(process, currentUser, "SELF_FORMATION_CERT_UPLOAD",
                "{\"formationId\":" + formationId + "}");
        return dto;
    }

    @Override
    @Transactional
    public void deleteMyFormation(Long formationId, User currentUser) {
        OnboardingProcess process = requireEditableProcess(currentUser);
        requireFormationOwnership(formationId, process.getAgent().getId());
        formationService.delete(formationId);
        auditService.log(process, currentUser, "SELF_FORMATION_DELETE",
                "{\"formationId\":" + formationId + "}");
    }

    /** Re-points the seeded CARTE_NATIONALE OnboardingDocument to the same StoredFile so legacy validation passes. */
    private void linkSeededOnboardingCinDocument(OnboardingProcess process, User currentUser) {
        List<OnboardingDocument> docs = onboardingDocumentRepository.findByProcess_IdOrderByIdAsc(process.getId());
        OnboardingDocument cinDoc = docs.stream()
                .filter(d -> d.getDocumentType() == AgentDocumentType.CARTE_NATIONALE)
                .findFirst()
                .orElse(null);
        if (cinDoc == null) {
            return;
        }
        StoredFile latest = storedFileRepository.findAll().stream()
                .filter(f -> f.getAgent() != null
                        && f.getAgent().getId().equals(process.getAgent().getId())
                        && f.getFileCategory() != null
                        && "AGENT_DOCUMENT".equals(f.getFileCategory().name()))
                .max(Comparator.comparing(StoredFile::getUploadedAt))
                .orElse(null);
        if (latest != null) {
            cinDoc.setStoredFile(latest);
            cinDoc.setUploadedBy(currentUser);
            cinDoc.setUploadedAt(LocalDateTime.now());
            cinDoc.setStatus(OnboardingDocumentStatus.PENDING_REVIEW);
            cinDoc.setRejectionReason(null);
        }
    }

    private DiplomeCreateUpdateRequest toDiplomePayload(OnboardingDiplomeRequest req, Long agentId) {
        return DiplomeCreateUpdateRequest.builder()
                .agentId(agentId)
                .dateObtention(req.getDateObtention())
                .niveau(req.getNiveau())
                .etablissement(req.getEtablissement())
                .specialite(req.getSpecialite())
                .codePays(req.getCodePays())
                .mention(req.getMention())
                .moyenne(req.getMoyenne())
                .build();
    }

    private FormationCreateUpdateRequest toFormationPayload(OnboardingFormationRequest req) {
        return FormationCreateUpdateRequest.builder()
                .intituleFormation(req.getIntituleFormation())
                .intituleStage(req.getIntituleStage())
                .dateDebut(req.getDateDebut())
                .dateFin(req.getDateFin())
                .build();
    }

    private AgentDocumentDto findCinDto(Long agentId) {
        return agentDocumentService.findByAgentId(agentId).stream()
                .filter(d -> d.getDocumentType() == AgentDocumentType.CARTE_NATIONALE)
                .findFirst()
                .orElse(null);
    }

    private AgentDocumentEntity findExistingCinEntity(Long agentId) {
        return agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(e -> e.getDocumentType() == AgentDocumentType.CARTE_NATIONALE)
                .findFirst()
                .orElse(null);
    }

    private void requireDiplomeOwnership(Long diplomeId, Long agentId) {
        DiplomeEntity d = diplomeRepository.findById(diplomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Diplome introuvable id=" + diplomeId));
        if (!d.getAgent().getId().equals(agentId)) {
            throw new ForbiddenScopeException("Diplome hors de votre perimetre");
        }
    }

    private void requireFormationOwnership(Long formationId, Long agentId) {
        FormationEntity f = formationRepository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation introuvable id=" + formationId));
        if (!f.getAgent().getId().equals(agentId)) {
            throw new ForbiddenScopeException("Formation hors de votre perimetre");
        }
    }

    private OnboardingProcess requireEditableProcess(User currentUser) {
        Long agentId = currentAgentId(currentUser);
        OnboardingProcess process = processRepository.findByAgent_Id(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding introuvable pour cet agent"));
        OnboardingStatus s = process.getStatus();
        if (s == OnboardingStatus.PENDING_VALIDATION
                || s == OnboardingStatus.VALIDATED
                || s == OnboardingStatus.ACTIVE
                || s == OnboardingStatus.REJECTED) {
            throw new BadRequestException("Le dossier onboarding n'est plus modifiable dans son etat actuel");
        }
        return process;
    }

    private void bumpStatus(OnboardingProcess process) {
        if (process.getStatus() == OnboardingStatus.PROFILE_INCOMPLETE) {
            process.setStatus(OnboardingStatus.IN_PROGRESS);
        }
    }

    private Long currentAgentId(User currentUser) {
        if (currentUser == null || currentUser.getAgent() == null) {
            throw new ForbiddenScopeException("Aucun agent associe a cet utilisateur");
        }
        return currentUser.getAgent().getId();
    }

    private Agent requireAgent(Long agentId) {
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable id=" + agentId));
    }
}
