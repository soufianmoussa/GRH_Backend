package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.MatriculeEntity;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.agent.enums.MatriculeStatus;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesProfessionnellesRepository;
import com.example.sirh.modules.agent.repository.MatriculeRepository;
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
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingCompletionMode;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingStepRepository;
import com.example.sirh.modules.onboarding.service.impl.AgentInitializationServiceImpl;
import com.example.sirh.modules.onboarding.service.impl.OnboardingDtoAssembler;
import com.example.sirh.modules.organization.repository.PosteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentInitializationServiceImplTest {

    @Mock private AgentRepository agentRepository;
    @Mock private MatriculeRepository matriculeRepository;
    @Mock private CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    @Mock private UserRepository userRepository;
    @Mock private GradeRepository gradeRepository;
    @Mock private EchelleRepository echelleRepository;
    @Mock private EchelonRepository echelonRepository;
    @Mock private PosteRepository posteRepository;
    @Mock private OnboardingProcessRepository processRepository;
    @Mock private OnboardingStepRepository stepRepository;
    @Mock private OnboardingDocumentRepository documentRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private OnboardingAuditService auditService;
    @Mock private OnboardingNotificationService notificationService;
    @Mock private OnboardingDtoAssembler assembler;

    @InjectMocks
    private AgentInitializationServiceImpl service;

    @Test
    void initializeCreatesIncompleteAgentSelfServiceOnboardingAndInvitation() {
        MatriculeEntity matricule = MatriculeEntity.builder()
                .id(10L)
                .matricule("M-001")
                .status(MatriculeStatus.DISPONIBLE)
                .build();
        GradeEntity grade = GradeEntity.builder().id(20L).code("G1").libelle("Grade").build();
        EchelleEntity echelle = EchelleEntity.builder().id(30L).echelle("1").build();
        EchelonEntity echelon = EchelonEntity.builder().id(40L).echelon("1").echelle(echelle).build();
        User admin = User.builder().id(1L).username("admin").build();

        when(userRepository.existsByUsername("agent@example.com")).thenReturn(false);
        when(matriculeRepository.findById(10L)).thenReturn(Optional.of(matricule));
        when(agentRepository.existsByMatricule("M-001")).thenReturn(false);
        when(gradeRepository.findById(20L)).thenReturn(Optional.of(grade));
        when(echelleRepository.findById(30L)).thenReturn(Optional.of(echelle));
        when(echelonRepository.findById(40L)).thenReturn(Optional.of(echelon));
        when(agentRepository.save(any(Agent.class))).thenAnswer(invocation -> {
            Agent agent = invocation.getArgument(0);
            agent.setId(100L);
            return agent;
        });
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(processRepository.save(any(OnboardingProcess.class))).thenAnswer(invocation -> {
            OnboardingProcess process = invocation.getArgument(0);
            process.setId(200L);
            return process;
        });
        when(assembler.toDetail(any(OnboardingProcess.class))).thenReturn(OnboardingDetailDto.builder().id(200L).build());

        OnboardingInitializeRequest request = OnboardingInitializeRequest.builder()
                .matriculeId(10L)
                .dateRecrutement(LocalDate.of(2026, 5, 17))
                .gradeId(20L)
                .echelleId(30L)
                .echelonId(40L)
                .email("Agent@Example.com")
                .telephone("0600000000")
                .build();

        OnboardingDetailDto result = service.initialize(request, admin);

        assertEquals(200L, result.getId());
        ArgumentCaptor<Agent> agentCaptor = ArgumentCaptor.forClass(Agent.class);
        verify(agentRepository).save(agentCaptor.capture());
        assertEquals(AgentStatus.INCOMPLETE, agentCaptor.getValue().getStatus());
        assertEquals(MatriculeStatus.AFFECTE, matricule.getStatus());

        ArgumentCaptor<OnboardingProcess> processCaptor = ArgumentCaptor.forClass(OnboardingProcess.class);
        verify(processRepository).save(processCaptor.capture());
        assertEquals(OnboardingCompletionMode.SELF_SERVICE, processCaptor.getValue().getCompletionMode());
        assertEquals(OnboardingStatus.PROFILE_INCOMPLETE, processCaptor.getValue().getStatus());

        ArgumentCaptor<User> invitedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(invitedUserCaptor.capture());
        assertFalse(invitedUserCaptor.getValue().isEnabled());
        verify(notificationService).prepareInvitation(eq(processCaptor.getValue()), eq(invitedUserCaptor.getValue()), eq("agent@example.com"));
        verify(stepRepository, times(6)).save(any());
        verify(documentRepository).save(any());
    }
}
