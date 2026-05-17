package com.example.sirh.modules.onboarding.event;

import java.time.LocalDateTime;

public record OnboardingInvitationEmailQueuedEvent(
        Long outboxId,
        Long invitationId,
        String email,
        String activationToken,
        LocalDateTime expiresAt
) {
}
