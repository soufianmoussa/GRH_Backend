package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationEmailMessage;

public interface OnboardingInvitationEmailSender {
    void send(OnboardingInvitationEmailMessage message);
}
