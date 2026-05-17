package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.onboarding.service.impl.SecureOnboardingInvitationTokenService;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SecureOnboardingInvitationTokenServiceTest {

    private final SecureOnboardingInvitationTokenService service = new SecureOnboardingInvitationTokenService();

    @Test
    void generatedTokensAreUniqueAndDoNotMatchHashes() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String token = service.generateToken();
            assertTrue(tokens.add(token));
            assertNotEquals(token, service.hashToken(token));
        }
    }
}
