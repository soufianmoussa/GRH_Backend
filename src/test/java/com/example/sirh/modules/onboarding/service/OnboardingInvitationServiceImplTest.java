package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.auth.entity.RefreshToken;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.auth.security.JwtUtil;
import com.example.sirh.modules.auth.service.IRefreshTokenService;
import com.example.sirh.modules.auth.service.PasswordPolicyValidator;
import com.example.sirh.modules.onboarding.dto.InvitationActivationRequest;
import com.example.sirh.modules.onboarding.dto.InvitationValidationRequest;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingInvitationStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.event.OnboardingInvitationEmailQueuedEvent;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationOutboxRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingProcessRepository;
import com.example.sirh.modules.onboarding.service.impl.OnboardingInvitationServiceImpl;
import com.example.sirh.shared.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnboardingInvitationServiceImplTest {

    @Mock private OnboardingInvitationRepository invitationRepository;
    @Mock private OnboardingInvitationOutboxRepository outboxRepository;
    @Mock private OnboardingProcessRepository processRepository;
    @Mock private UserRepository userRepository;
    @Mock private OnboardingInvitationTokenService tokenService;
    @Mock private PasswordPolicyValidator passwordPolicyValidator;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private IRefreshTokenService refreshTokenService;
    @Mock private OnboardingAuditService auditService;
    @Mock private OnboardingStepService stepService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OnboardingInvitationServiceImpl service;

    private OnboardingProcess process;
    private User user;
    private User admin;

    @BeforeEach
    void setUp() {
        Agent agent = new Agent();
        agent.setId(10L);
        process = OnboardingProcess.builder()
                .agent(agent)
                .status(OnboardingStatus.PROFILE_INCOMPLETE)
                .build();
        process.setId(20L);
        user = User.builder().id(30L).username("agent@example.com").enabled(false).build();
        admin = User.builder().id(40L).username("admin").build();
        ReflectionTestUtils.setField(service, "expirationHours", 48L);
    }

    @Test
    void createInvitationRevokesPreviousPendingAndQueuesEmailAfterCommit() {
        OnboardingInvitation previous = OnboardingInvitation.builder()
                .id(1L)
                .process(process)
                .user(user)
                .status(OnboardingInvitationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();
        when(invitationRepository.findByProcess_IdAndStatusIn(eq(20L), any())).thenReturn(List.of(previous));
        when(invitationRepository.countByProcess_Id(20L)).thenReturn(1);
        when(tokenService.generateToken()).thenReturn("raw-token");
        when(tokenService.hashToken("raw-token")).thenReturn("token-hash");
        when(invitationRepository.existsByTokenHash("token-hash")).thenReturn(false);
        when(invitationRepository.save(any(OnboardingInvitation.class))).thenAnswer(invocation -> {
            OnboardingInvitation invitation = invocation.getArgument(0);
            invitation.setId(2L);
            return invitation;
        });
        when(outboxRepository.save(any(OnboardingInvitationOutbox.class))).thenAnswer(invocation -> {
            OnboardingInvitationOutbox outbox = invocation.getArgument(0);
            outbox.setId(3L);
            return outbox;
        });

        var dispatch = service.createInvitation(process, user, "agent@example.com", admin);

        assertEquals(OnboardingInvitationStatus.REVOKED, previous.getStatus());
        assertNotNull(previous.getRevokedAt());
        assertEquals("raw-token", dispatch.rawToken());
        assertEquals(1, dispatch.invitation().getResendCount());
        verify(outboxRepository).save(argThat(outbox ->
                "token-hash".equals(outbox.getToken())
                        && outbox.getInvitation() == dispatch.invitation()
                        && "PENDING".equals(outbox.getStatus())));
        verify(eventPublisher).publishEvent(any(OnboardingInvitationEmailQueuedEvent.class));
    }

    @Test
    void validateFailsAndExpiresExpiredInvitation() {
        OnboardingInvitation invitation = pendingInvitation(LocalDateTime.now().minusMinutes(1));
        when(tokenService.hashToken("expired")).thenReturn("expired-hash");
        when(invitationRepository.findByTokenHash("expired-hash")).thenReturn(Optional.of(invitation));

        assertThrows(BadRequestException.class,
                () -> service.validate(new InvitationValidationRequest("expired")));

        assertEquals(OnboardingInvitationStatus.EXPIRED, invitation.getStatus());
    }

    @Test
    void activationEnablesAccountAndMarksInvitationUsed() {
        OnboardingInvitation invitation = pendingInvitation(LocalDateTime.now().plusHours(1));
        when(tokenService.hashToken("valid")).thenReturn("valid-hash");
        when(invitationRepository.findByTokenHash("valid-hash")).thenReturn(Optional.of(invitation));
        when(passwordEncoder.encode("Password123!")).thenReturn("encoded");
        when(refreshTokenService.createRefreshToken(30L)).thenReturn(RefreshToken.builder().token("refresh-token").user(user).build());
        when(jwtUtil.generateToken(user, user.getMatricule())).thenReturn("jwt-token");

        var response = service.activate(new InvitationActivationRequest("valid", "Password123!", "Password123!"));

        assertTrue(response.activated());
        assertTrue(user.isEnabled());
        assertEquals("encoded", user.getPassword());
        assertEquals(OnboardingInvitationStatus.USED, invitation.getStatus());
        assertNotNull(invitation.getUsedAt());
        verify(passwordPolicyValidator).validate("Password123!", "agent@example.com");
        verify(userRepository).save(user);
        verify(stepService).markCompleted(process, OnboardingStepType.ACCOUNT_ACTIVATION, user);
        verify(stepService).markInProgress(process, OnboardingStepType.PROFILE);
    }

    @Test
    void usedOrRevokedTokenCannotBeReused() {
        OnboardingInvitation invitation = pendingInvitation(LocalDateTime.now().plusHours(1));
        invitation.setStatus(OnboardingInvitationStatus.USED);
        when(tokenService.hashToken("used")).thenReturn("used-hash");
        when(invitationRepository.findByTokenHash("used-hash")).thenReturn(Optional.of(invitation));

        assertThrows(BadRequestException.class,
                () -> service.activate(new InvitationActivationRequest("used", "Password123!", "Password123!")));
        verify(userRepository, never()).save(any());
    }

    @Test
    void resendInvalidatesOldTokenAndCreatesNewInvitation() {
        when(processRepository.findById(20L)).thenReturn(Optional.of(process));
        when(userRepository.findByAgentId(10L)).thenReturn(List.of(user));
        when(tokenService.generateToken()).thenReturn("new-token");
        when(tokenService.hashToken("new-token")).thenReturn("new-hash");
        when(invitationRepository.existsByTokenHash("new-hash")).thenReturn(false);
        when(invitationRepository.save(any(OnboardingInvitation.class))).thenAnswer(invocation -> {
            OnboardingInvitation invitation = invocation.getArgument(0);
            invitation.setId(5L);
            return invitation;
        });
        when(outboxRepository.save(any(OnboardingInvitationOutbox.class))).thenAnswer(invocation -> {
            OnboardingInvitationOutbox outbox = invocation.getArgument(0);
            outbox.setId(6L);
            return outbox;
        });

        var status = service.resendInvitation(20L, admin);

        assertEquals(OnboardingInvitationStatus.PENDING, status.status());
        verify(eventPublisher).publishEvent(any(OnboardingInvitationEmailQueuedEvent.class));
    }

    private OnboardingInvitation pendingInvitation(LocalDateTime expiresAt) {
        return OnboardingInvitation.builder()
                .id(9L)
                .process(process)
                .user(user)
                .status(OnboardingInvitationStatus.PENDING)
                .expiresAt(expiresAt)
                .build();
    }
}
