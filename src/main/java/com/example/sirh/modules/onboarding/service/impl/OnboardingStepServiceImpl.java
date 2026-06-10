package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.entity.OnboardingStep;
import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import com.example.sirh.modules.onboarding.repository.OnboardingStepRepository;
import com.example.sirh.modules.onboarding.service.OnboardingStepService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OnboardingStepServiceImpl implements OnboardingStepService {

    private final OnboardingStepRepository stepRepository;

    @Override
    @Transactional
    public void markInProgress(OnboardingProcess process, OnboardingStepType stepType) {
        OnboardingStep step = stepRepository.findByProcess_IdAndStepType(process.getId(), stepType)
                .orElseGet(() -> stepRepository.save(OnboardingStep.builder()
                        .process(process)
                        .stepType(stepType)
                        .status(OnboardingStepStatus.PENDING)
                        .build()));
        if (step.getStatus() == OnboardingStepStatus.PENDING) {
            step.setStatus(OnboardingStepStatus.IN_PROGRESS);
        }
        if (process.getCurrentStep() == null
                || rank(process.getCurrentStep()) < rank(stepType)) {
            process.setCurrentStep(stepType);
        }
    }

    @Override
    @Transactional
    public void markCompleted(OnboardingProcess process, OnboardingStepType stepType, User actor) {
        OnboardingStep step = stepRepository.findByProcess_IdAndStepType(process.getId(), stepType)
                .orElseGet(() -> stepRepository.save(OnboardingStep.builder()
                        .process(process)
                        .stepType(stepType)
                        .status(OnboardingStepStatus.PENDING)
                        .build()));
        if (step.getStatus() == OnboardingStepStatus.COMPLETED) {
            return;
        }
        step.setStatus(OnboardingStepStatus.COMPLETED);
        step.setCompletedBy(actor);
        step.setCompletedAt(LocalDateTime.now());
        refreshCurrentStep(process);
    }

    @Override
    @Transactional
    public void markPending(OnboardingProcess process, OnboardingStepType stepType) {
        OnboardingStep step = stepRepository.findByProcess_IdAndStepType(process.getId(), stepType)
                .orElseGet(() -> stepRepository.save(OnboardingStep.builder()
                        .process(process)
                        .stepType(stepType)
                        .status(OnboardingStepStatus.PENDING)
                        .build()));
        step.setStatus(OnboardingStepStatus.PENDING);
        step.setCompletedBy(null);
        step.setCompletedAt(null);
    }

    @Override
    @Transactional
    public void refreshCurrentStep(OnboardingProcess process) {
        OnboardingStepType next = OnboardingStepType.ordered().stream()
                .filter(type -> stepRepository.findByProcess_IdAndStepType(process.getId(), type)
                        .map(s -> s.getStatus() != OnboardingStepStatus.COMPLETED)
                        .orElse(true))
                .findFirst()
                .orElse(OnboardingStepType.VALIDATION);
        process.setCurrentStep(next);
    }

    @Override
    @Transactional(readOnly = true)
    public int computeProgressPercent(Long processId) {
        long total = stepRepository.countByProcess_Id(processId);
        if (total == 0) {
            return 0;
        }
        long completed = stepRepository.countByProcess_IdAndStatus(processId, OnboardingStepStatus.COMPLETED);
        return (int) Math.round((completed * 100.0) / total);
    }

    private int rank(OnboardingStepType type) {
        return OnboardingStepType.ordered().indexOf(type);
    }
}
