package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import com.example.sirh.modules.onboarding.event.OnboardingInvitationEmailQueuedEvent;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationOutboxRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository;
import com.example.sirh.modules.onboarding.service.impl.OnboardingInvitationEmailDispatcher;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnboardingInvitationEmailDispatcherTest {

    @Mock private OnboardingInvitationOutboxRepository outboxRepository;
    @Mock private OnboardingInvitationRepository invitationRepository;
    @Mock private OnboardingInvitationEmailSender emailSender;
    @Mock private OnboardingAuditService auditService;

    @InjectMocks
    private OnboardingInvitationEmailDispatcher dispatcher;

    private OnboardingInvitationOutbox outbox;
    private OnboardingInvitation invitation;

    @BeforeEach
    void setUp() {
        outbox = OnboardingInvitationOutbox.builder().id(1L).status("PENDING").attempts(0).build();
        invitation = OnboardingInvitation.builder().id(2L).build();
        ReflectionTestUtils.setField(dispatcher, "activationUrlPrefix", "https://sirh.test/activate?token=");
    }

    @Test
    void dispatchMarksOutboxSentWhenSenderSucceeds() {
        when(outboxRepository.findById(1L)).thenReturn(Optional.of(outbox));
        when(invitationRepository.findById(2L)).thenReturn(Optional.of(invitation));

        dispatcher.dispatch(new OnboardingInvitationEmailQueuedEvent(
                1L, 2L, "agent@example.com", "raw-token", LocalDateTime.now().plusHours(48)));

        assertEquals("SENT", outbox.getStatus());
        assertEquals(1, outbox.getAttempts());
        assertNotNull(outbox.getSentAt());
        assertNotNull(invitation.getLastSentAt());
        verify(emailSender).send(argThat(message -> message.activationLink().endsWith("raw-token")));
    }

    @Test
    void smtpFailureDoesNotThrowAndKeepsOutboxFailed() {
        when(outboxRepository.findById(1L)).thenReturn(Optional.of(outbox));
        when(invitationRepository.findById(2L)).thenReturn(Optional.of(invitation));
        doThrow(new IllegalStateException("SMTP unavailable"))
                .when(emailSender).send(any(OnboardingInvitationEmailMessage.class));

        assertDoesNotThrow(() -> dispatcher.dispatch(new OnboardingInvitationEmailQueuedEvent(
                1L, 2L, "agent@example.com", "raw-token", LocalDateTime.now().plusHours(48))));

        assertEquals("FAILED", outbox.getStatus());
        assertEquals(1, outbox.getAttempts());
        assertEquals("SMTP unavailable", outbox.getLastError());
    }
}
