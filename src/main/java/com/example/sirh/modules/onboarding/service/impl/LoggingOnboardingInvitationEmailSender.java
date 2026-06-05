package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.onboarding.service.OnboardingInvitationEmailSender;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Dev/test fallback sender — prints the activation link to the application log
 * instead of dispatching a real email. Active when {@code app.email.provider}
 * is unset or equals {@code log}.
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "app.email.provider", havingValue = "log", matchIfMissing = true)
public class LoggingOnboardingInvitationEmailSender implements OnboardingInvitationEmailSender {

    @Override
    public void send(OnboardingInvitationEmailMessage message) {
        log.info("Queued onboarding invitation email to {} expiring at {}", message.email(), message.expiresAt());
        log.debug("Onboarding invitation activation link for {}: {}", message.email(), message.activationLink());
    }
}
