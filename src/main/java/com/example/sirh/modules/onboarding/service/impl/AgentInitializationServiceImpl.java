package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.CoordonneesProfessionnelles;
import com.example.sirh.modules.agent.entity.MatriculeEntity;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.agent.enums.MatriculeStatus;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesProfessionnellesRepository;
import com.example.sirh.modules.agent.repository.MatriculeRepository;
import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.entity.GradeEntity;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.repository.GradeRepository;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.dto.OnboardingInitializeRequest;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.entity.OnboardingStep;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingStepRepository;
import com.example.sirh.modules.onboarding.service.AgentInitializationService;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import com.example.sirh.modules.onboarding.service.OnboardingNotificationService;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgentInitializationServiceImpl implements AgentInitializationService {

    private final AgentRepository agentRepository;
    private final MatriculeRepository matriculeRepository;
    private final CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final EchelleRepository echelleRepository;
    private final EchelonRepository echelonRepository;
    private final PosteRepository posteRepository;
    private final OnboardingProcessRepository processRepository;
    private final OnboardingStepRepository stepRepository;
    private final OnboardingDocumentRepository documentRepository;
    private final PasswordEncoder passwordEncoder;
    private final OnboardingAuditService auditService;
    private final OnboardingNotificationService notificationService;
    private final OnboardingDtoAssembler assembler;

    @Override
    @Transactional
    public OnboardingDetailDto initialize(OnboardingInitializeRequest request, User currentUser) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByUsername(email)) {
            throw new ConflictException("Un compte existe deja avec cet email");
        }

        MatriculeEntity matricule = resolveMatricule(request);
        if (matricule.getStatus() != MatriculeStatus.DISPONIBLE) {
            throw new BadRequestException("Le matricule n'est pas disponible");
        }
        if (agentRepository.existsByMatricule(matricule.getMatricule())) {
            throw new ConflictException("Un agent existe deja avec ce matricule");
        }

        GradeEntity grade = gradeRepository.findById(request.getGradeId())
                .orElseThrow(() -> new ResourceNotFoundException("Grade introuvable id=" + request.getGradeId()));
        EchelleEntity echelle = echelleRepository.findById(request.getEchelleId())
                .orElseThrow(() -> new ResourceNotFoundException("Echelle introuvable id=" + request.getEchelleId()));
        EchelonEntity echelon = echelonRepository.findById(request.getEchelonId())
                .orElseThrow(() -> new ResourceNotFoundException("Echelon introuvable id=" + request.getEchelonId()));

        if (echelon.getEchelle() != null && !echelon.getEchelle().getId().equals(echelle.getId())) {
            throw new BadRequestException("L'echelon ne correspond pas a l'echelle selectionnee");
        }
        com.example.sirh.modules.organization.entity.PosteEntity poste = null;
        if (request.getPosteId() != null) {
            poste = posteRepository.findById(request.getPosteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Poste introuvable id=" + request.getPosteId()));
        }

        Agent agent = new Agent();
        agent.setMatricule(matricule.getMatricule());
        agent.setStatus(AgentStatus.INCOMPLETE);
        agent.setGrade(grade);
        agent.setEchelle(echelle);
        agent.setEchelon(echelon);
        agent = agentRepository.save(agent);

        CoordonneesProfessionnelles coordonnees = CoordonneesProfessionnelles.builder()
                .agent(agent)
                .emailPro(email)
                .telPortable(request.getTelephone())
                .build();
        coordonneesProfessionnellesRepository.save(coordonnees);

        matricule.setStatus(MatriculeStatus.AFFECTE);
        applyMatriculeFields(matricule, request);

        User invitedUser = new User();
        invitedUser.setUsername(email);
        invitedUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString() + "Aa1!"));
        invitedUser.setRoles(Set.of(Role.AGENT));
        invitedUser.setAgent(agent);
        invitedUser.setMatricule(agent.getMatricule());
        invitedUser.setEnabled(false);
        invitedUser = userRepository.save(invitedUser);

        OnboardingProcess process = OnboardingProcess.builder()
                .agent(agent)
                .matricule(matricule)
                .poste(poste)
                .completionMode(OnboardingCompletionMode.SELF_SERVICE)
                .status(OnboardingStatus.PROFILE_INCOMPLETE)
                .currentStep(OnboardingStepType.ACCOUNT_ACTIVATION)
                .createdBy(currentUser)
                .build();
        process = processRepository.save(process);

        createInitialSteps(process);
        createInitialDocuments(process, agent);
        auditService.log(process, currentUser, "INITIALIZE", "{\"mode\":\"SELF_SERVICE\"}");
        notificationService.prepareInvitation(process, invitedUser, email);

        return assembler.toDetail(process);
    }

    private MatriculeEntity resolveMatricule(OnboardingInitializeRequest request) {
        if (request.getMatriculeId() != null) {
            return matriculeRepository.findById(request.getMatriculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Matricule introuvable id=" + request.getMatriculeId()));
        }
        if (request.getMatricule() == null || request.getMatricule().isBlank()) {
            throw new BadRequestException("Le matricule est obligatoire");
        }
        if (matriculeRepository.existsByMatricule(request.getMatricule())) {
            throw new ConflictException("Ce matricule existe deja");
        }
        return matriculeRepository.save(MatriculeEntity.builder()
                .matricule(request.getMatricule().trim())
                .dateRecrutement(request.getDateRecrutement())
                .domaine(request.getDomaine())
                .sousDomaine(request.getSousDomaine())
                .categorie(request.getCategorie())
                .typeContrat(request.getTypeContrat())
                .status(MatriculeStatus.DISPONIBLE)
                .build());
    }

    private void applyMatriculeFields(MatriculeEntity matricule, OnboardingInitializeRequest request) {
        matricule.setDateRecrutement(request.getDateRecrutement());
        matricule.setDomaine(request.getDomaine());
        matricule.setSousDomaine(request.getSousDomaine());
        matricule.setCategorie(request.getCategorie());
        matricule.setTypeContrat(request.getTypeContrat());
    }

    private void createInitialSteps(OnboardingProcess process) {
        // MATRICULE_ALLOCATION is completed by the time we get here (matricule has just been affected).
        stepRepository.save(OnboardingStep.builder()
                .process(process)
                .stepType(OnboardingStepType.MATRICULE_ALLOCATION)
                .status(OnboardingStepStatus.COMPLETED)
                .completedAt(java.time.LocalDateTime.now())
                .build());
        // ACCOUNT_ACTIVATION is the next thing the agent must do (set password via invitation link).
        stepRepository.save(OnboardingStep.builder()
                .process(process)
                .stepType(OnboardingStepType.ACCOUNT_ACTIVATION)
                .status(OnboardingStepStatus.IN_PROGRESS)
                .build());
        for (OnboardingStepType type : new OnboardingStepType[]{
                OnboardingStepType.PROFILE,
                OnboardingStepType.DOCUMENTS,
                OnboardingStepType.REVIEW,
                OnboardingStepType.VALIDATION}) {
            stepRepository.save(OnboardingStep.builder()
                    .process(process)
                    .stepType(type)
                    .status(OnboardingStepStatus.PENDING)
                    .build());
        }
    }

    private void createInitialDocuments(OnboardingProcess process, Agent agent) {
        documentRepository.save(OnboardingDocument.builder()
                .process(process)
                .agent(agent)
                .documentType(AgentDocumentType.CARTE_NATIONALE)
                .title("Carte nationale")
                .required(true)
                .build());
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
