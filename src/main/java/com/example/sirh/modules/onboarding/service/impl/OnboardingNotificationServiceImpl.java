package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationService;
import com.example.sirh.modules.onboarding.service.OnboardingNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OnboardingNotificationServiceImpl implements OnboardingNotificationService {

    private final OnboardingInvitationService invitationService;

    @Override
    @Transactional
    public void prepareInvitation(OnboardingProcess process, User invitedUser, String email) {
        invitationService.createInvitation(process, invitedUser, email, process.getCreatedBy());
    }
}
