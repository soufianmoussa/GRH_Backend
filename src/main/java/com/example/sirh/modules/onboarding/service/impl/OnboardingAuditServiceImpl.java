package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingActionLog;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.repository.OnboardingActionLogRepository;
import com.example.sirh.modules.onboarding.service.OnboardingAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OnboardingAuditServiceImpl implements OnboardingAuditService {

    private final OnboardingActionLogRepository repository;

    @Override
    @Transactional
    public void log(OnboardingProcess process, User actor, String action, String metadataJson) {
        repository.save(OnboardingActionLog.builder()
                .process(process)
                .agent(process.getAgent())
                .actorUser(actor)
                .action(action)
                .metadataJson(metadataJson)
                .build());
    }
}
