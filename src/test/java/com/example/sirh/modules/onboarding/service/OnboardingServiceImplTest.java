package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.service.AgentCreationService;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.onboarding.dto.OnboardingAssistantContextDto;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.entity.OnboardingStep;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingStepRepository;
import com.example.sirh.modules.onboarding.service.impl.OnboardingDtoAssembler;
import com.example.sirh.modules.onboarding.service.impl.OnboardingServiceImpl;
import com.example.sirh.shared.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceImplTest {

    @Mock private OnboardingProcessRepository processRepository;
    @Mock private OnboardingDocumentRepository documentRepository;
    @Mock private OnboardingStepRepository stepRepository;
    @Mock private StoredFileRepository storedFileRepository;
    @Mock private AgentRepository agentRepository;
    @Mock private AgentCreationService agentCreationService;
    @Mock private MinioStorageService minioStorageService;
    @Mock private DiplomeRepository diplomeRepository;
    @Mock private OnboardingAuditService auditService;
    @Mock private OnboardingDtoAssembler assembler;
    @Mock private OnboardingStepService stepService;
    @Mock private OnboardingInvitationService invitationService;
    @Mock private com.example.sirh.modules.onboarding.service.impl.OnboardingSubmissionValidator submissionValidator;
    @Mock private OnboardingDocumentOcrService ocrService;
    @Mock private com.example.sirh.modules.agent.repository.AgentDocumentRepository agentDocumentRepository;
    @Mock private com.example.sirh.modules.agent.service.AgentDocumentService agentDocumentService;
    @Mock private com.example.sirh.modules.onboarding.service.impl.OnboardingConfirmationEmailSender confirmationEmailSender;
    @Mock private com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository invitationRepository;
    @Mock private com.example.sirh.modules.organization.service.AffectationAgentPosteService affectationService;
    @Mock private com.example.sirh.modules.organization.repository.PosteRepository posteRepository;

    @InjectMocks
    private OnboardingServiceImpl service;

    private Agent agent;
    private OnboardingProcess process;
    private User admin;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(100L);
        agent.setStatus(AgentStatus.INCOMPLETE);
        process = OnboardingProcess.builder()
                .agent(agent)
                .status(OnboardingStatus.PROFILE_INCOMPLETE)
                .completionMode(OnboardingCompletionMode.SELF_SERVICE)
                .build();
        process.setId(200L);
        admin = User.builder().id(1L).username("admin").build();
    }

    @Test
    void startAssistedSwitchesModeAndMovesToInProgress() {
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));
        when(assembler.toDetail(process)).thenReturn(OnboardingDetailDto.builder().id(200L).build());

        service.startAssisted(200L, admin);

        assertEquals(OnboardingCompletionMode.ASSISTED, process.getCompletionMode());
        assertEquals(OnboardingStatus.IN_PROGRESS, process.getStatus());
        verify(auditService).log(process, admin, "START_ASSISTED", null);
    }

    @Test
    void assistedProfileUpdateRequiresAssistedMode() {
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));

        assertThrows(BadRequestException.class,
                () -> service.updateProfileAssisted(200L, new AgentCreateRequest(), admin));
        verify(agentCreationService, never()).updateFull(anyLong(), any());
    }

    @Test
    void submitMovesAgentAndOnboardingToPendingValidation() {
        process.setStatus(OnboardingStatus.IN_PROGRESS);
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));
        // La complétude est désormais déléguée à OnboardingSubmissionValidator (mocké : dossier complet).
        when(assembler.toDetail(process)).thenReturn(OnboardingDetailDto.builder().id(200L).build());

        service.submit(200L, admin);

        verify(submissionValidator).validate(process);
        verify(submissionValidator).syncOnboardingDocuments(process, admin);

        assertEquals(OnboardingStatus.PENDING_VALIDATION, process.getStatus());
        assertEquals(AgentStatus.PENDING_VALIDATION, agent.getStatus());
        assertEquals(admin, process.getSubmittedBy());
        assertNotNull(process.getSubmittedAt());
    }

    @Test
    void validateRequiresSubmittedAgentPendingValidation() {
        process.setStatus(OnboardingStatus.PENDING_VALIDATION);
        agent.setStatus(AgentStatus.INCOMPLETE);
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));

        assertThrows(BadRequestException.class, () -> service.validateOnboarding(200L, admin));
        verify(agentRepository, never()).save(any());
    }

    @Test
    void validateActivatesAgentAndMarksOnboardingValidated() {
        process.setStatus(OnboardingStatus.PENDING_VALIDATION);
        agent.setStatus(AgentStatus.PENDING_VALIDATION);
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));
        when(documentRepository.existsByProcess_IdAndRequiredTrueAndStatusNot(200L, com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus.VALIDATED))
                .thenReturn(false);
        when(assembler.toDetail(process)).thenReturn(OnboardingDetailDto.builder().id(200L).build());

        service.validateOnboarding(200L, admin);

        assertEquals(AgentStatus.ACTIVE, agent.getStatus());
        assertEquals(OnboardingStatus.VALIDATED, process.getStatus());
        assertEquals(admin, process.getValidatedBy());
        verify(agentRepository).save(agent);
    }

    @Test
    void describeForAssistantBuildsScopedSnapshotForOwnAgent() {
        process.setStatus(OnboardingStatus.IN_PROGRESS);
        process.setCurrentStep(OnboardingStepType.DOCUMENTS);
        User agentUser = User.builder().id(7L).username("agent").agent(agent).build();

        when(processRepository.findByAgent_Id(100L)).thenReturn(Optional.of(process));
        OnboardingStep profileStep = OnboardingStep.builder()
                .stepType(OnboardingStepType.PROFILE).status(OnboardingStepStatus.COMPLETED).build();
        OnboardingStep documentsStep = OnboardingStep.builder()
                .stepType(OnboardingStepType.DOCUMENTS).status(OnboardingStepStatus.IN_PROGRESS).build();
        when(stepRepository.findByProcess_IdOrderByIdAsc(200L)).thenReturn(List.of(profileStep, documentsStep));
        when(submissionValidator.collectMissing(process)).thenReturn(List.of("Photo de profil"));

        OnboardingDocument rejected = OnboardingDocument.builder()
                .documentType(AgentDocumentType.ACTE_MARIAGE).title("Acte de mariage")
                .status(OnboardingDocumentStatus.REJECTED).rejectionReason("Document illisible").build();
        OnboardingDocument ok = OnboardingDocument.builder()
                .documentType(AgentDocumentType.PHOTO_PROFIL).title("Photo de profil")
                .status(OnboardingDocumentStatus.PENDING_REVIEW).build();
        when(documentRepository.findByProcess_IdOrderByIdAsc(200L)).thenReturn(List.of(rejected, ok));
        when(documentRepository.existsByProcess_IdAndRequiredTrueAndStatus(200L, OnboardingDocumentStatus.REJECTED))
                .thenReturn(true);
        when(stepService.computeProgressPercent(200L)).thenReturn(50);

        OnboardingAssistantContextDto snapshot = service.describeForAssistant(agentUser);

        assertEquals("IN_PROGRESS", snapshot.status());
        assertEquals("DOCUMENTS", snapshot.currentStep());
        assertEquals(50, snapshot.progressPercent());
        assertEquals(List.of("PROFILE"), snapshot.completedSteps());
        assertEquals(List.of("Photo de profil"), snapshot.missingItems());
        assertEquals(1, snapshot.rejectedDocuments().size());
        assertEquals("Acte de mariage", snapshot.rejectedDocuments().get(0).title());
        assertEquals("Document illisible", snapshot.rejectedDocuments().get(0).reason());
        // Missing items + a rejected required document => submission must be blocked.
        assertFalse(snapshot.canSubmit());
    }

    @Test
    void rejectSubmittedDossierRejectsAgentAndOnboarding() {
        process.setStatus(OnboardingStatus.PENDING_VALIDATION);
        agent.setStatus(AgentStatus.PENDING_VALIDATION);
        when(processRepository.findById(200L)).thenReturn(Optional.of(process));
        when(assembler.toDetail(process)).thenReturn(OnboardingDetailDto.builder().id(200L).build());

        service.rejectOnboarding(200L, "Incomplete dossier", admin);

        assertEquals(OnboardingStatus.REJECTED, process.getStatus());
        assertEquals(AgentStatus.REJECTED, agent.getStatus());
        assertEquals("Incomplete dossier", process.getRejectionReason());
    }
}
