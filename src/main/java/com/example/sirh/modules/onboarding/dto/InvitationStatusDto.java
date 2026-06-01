package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.onboarding.enums.OnboardingInvitationStatus;

import java.time.LocalDateTime;

public record InvitationStatusDto(
        OnboardingInvitationStatus status,
        String email,
        LocalDateTime expiresAt,
        LocalDateTime usedAt,
        LocalDateTime revokedAt,
        LocalDateTime lastSentAt,
        int resendCount,
        long queuedEmails
) {
}
