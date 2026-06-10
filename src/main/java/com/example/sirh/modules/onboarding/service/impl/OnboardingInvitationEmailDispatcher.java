package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import com.example.sirh.modules.onboarding.event.OnboardingInvitationEmailQueuedEvent;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationOutboxRepository;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationRepository;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationEmailSender;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class OnboardingInvitationEmailDispatcher {

    private final OnboardingInvitationOutboxRepository outboxRepository;
    private final OnboardingInvitationRepository invitationRepository;
    private final OnboardingInvitationEmailSender emailSender;
    private final OnboardingAuditService auditService;

    // URL canonique de la page d'activation (évite le saut de redirection /onboarding/activate -> /activation, Issue #3).
    @Value("${onboarding.invitation.frontend-activation-url:http://localhost:4200/activation?token=}")
    private String activationUrlPrefix;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void dispatch(OnboardingInvitationEmailQueuedEvent event) {
        OnboardingInvitationOutbox outbox = outboxRepository.findById(event.outboxId())
                .orElseThrow(() -> new IllegalStateException("Invitation outbox not found id=" + event.outboxId()));
        OnboardingInvitation invitation = invitationRepository.findById(event.invitationId())
                .orElseThrow(() -> new IllegalStateException("Invitation not found id=" + event.invitationId()));

        outbox.setAttempts(outbox.getAttempts() + 1);
        try {
            String activationLink = activationUrlPrefix + event.activationToken();
            String recipientName = resolveRecipientName(invitation);
            emailSender.send(new OnboardingInvitationEmailMessage(
                    event.email(),
                    recipientName,
                    activationLink,
                    event.expiresAt(),
                    "Contactez votre service RH si vous n'etes pas a l'origine de cette invitation."
            ));
            LocalDateTime now = LocalDateTime.now();
            outbox.setStatus("SENT");
            outbox.setSentAt(now);
            outbox.setLastSentAt(now);
            outbox.setLastError(null);
            invitation.setLastSentAt(now);
            auditService.log(invitation.getProcess(), null, "INVITATION_EMAIL_SENT",
                    "{\"invitationId\":" + invitation.getId() + "}");
        } catch (Exception ex) {
            outbox.setStatus("FAILED");
            outbox.setLastError(sanitizeError(ex.getMessage()));
            auditService.log(invitation.getProcess(), null, "INVITATION_EMAIL_FAILED",
                    "{\"invitationId\":" + invitation.getId() + "}");
            log.warn("Onboarding invitation email dispatch failed for outbox id={}: {}",
                    outbox.getId(), outbox.getLastError());
            log.debug("Onboarding invitation email dispatch failure details", ex);
        }
    }

    private String resolveRecipientName(OnboardingInvitation invitation) {
        Agent agent = invitation.getProcess() == null ? null : invitation.getProcess().getAgent();
        if (agent == null) {
            return null;
        }
        String prenom = agent.getPrenom() == null ? "" : agent.getPrenom().trim();
        String nom = agent.getNom() == null ? "" : agent.getNom().trim();
        String full = (prenom + " " + nom).trim();
        return full.isEmpty() ? null : full;
    }

    private String sanitizeError(String message) {
        if (message == null) {
            return "Unknown email dispatch error";
        }
        return message.length() > 1000 ? message.substring(0, 1000) : message;
    }
}
