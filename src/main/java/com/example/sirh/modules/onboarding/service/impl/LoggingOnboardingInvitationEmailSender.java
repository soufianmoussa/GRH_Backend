package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.onboarding.service.OnboardingInvitationEmailSender;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoggingOnboardingInvitationEmailSender implements OnboardingInvitationEmailSender {

    @Override
    public void send(OnboardingInvitationEmailMessage message) {
        log.info("Queued onboarding invitation email to {} expiring at {}", message.email(), message.expiresAt());
        log.debug("Onboarding invitation activation link for {}: {}", message.email(), message.activationLink());
    }
}
