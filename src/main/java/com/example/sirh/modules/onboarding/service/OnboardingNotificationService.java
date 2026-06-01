package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;

public interface OnboardingNotificationService {
    void prepareInvitation(OnboardingProcess process, User invitedUser, String email);
}
