package com.example.sirh.modules.onboarding.service.model;

import java.time.LocalDateTime;

public record OnboardingInvitationEmailMessage(
        String email,
        String recipientName,
        String activationLink,
        LocalDateTime expiresAt,
        String supportMessage
) {
}
