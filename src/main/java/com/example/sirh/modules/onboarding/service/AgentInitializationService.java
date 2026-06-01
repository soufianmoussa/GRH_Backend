package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.dto.OnboardingInitializeRequest;

public interface AgentInitializationService {
    OnboardingDetailDto initialize(OnboardingInitializeRequest request, User currentUser);
}
