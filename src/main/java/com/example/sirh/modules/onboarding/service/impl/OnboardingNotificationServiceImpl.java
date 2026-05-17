package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.repository.OnboardingInvitationOutboxRepository;
import com.example.sirh.modules.onboarding.service.OnboardingNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OnboardingNotificationServiceImpl implements OnboardingNotificationService {

    private final OnboardingInvitationOutboxRepository repository;

    @Override
    @Transactional
    public void prepareInvitation(OnboardingProcess process, User invitedUser, String email) {
        repository.save(OnboardingInvitationOutbox.builder()
                .process(process)
                .agent(process.getAgent())
                .user(invitedUser)
                .email(email)
                .token(UUID.randomUUID().toString())
                .status("PENDING")
                .build());
    }
}
