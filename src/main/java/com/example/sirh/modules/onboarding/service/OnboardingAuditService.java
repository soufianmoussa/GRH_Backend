package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;

public interface OnboardingAuditService {
    void log(OnboardingProcess process, User actor, String action, String metadataJson);
}
