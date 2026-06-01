package com.example.sirh.modules.onboarding.service;

public interface OnboardingInvitationTokenService {
    String generateToken();
    String hashToken(String token);
}
