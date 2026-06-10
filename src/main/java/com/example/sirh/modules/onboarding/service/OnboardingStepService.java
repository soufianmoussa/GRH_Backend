package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;

/**
 * Centralizes onboarding step transitions and progress computation.
 * Step rows are pre-created by {@code AgentInitializationService} and progressed
 * through {@link #markInProgress} / {@link #markCompleted}. Progress is derived
 * exclusively from these rows so frontend and other services agree on a single
 * percentage.
 */
public interface OnboardingStepService {

    /** Mark a step as IN_PROGRESS (idempotent if already in progress or completed). */
    void markInProgress(OnboardingProcess process, OnboardingStepType stepType);

    /** Mark a step as COMPLETED and stamp the actor / timestamp. */
    void markCompleted(OnboardingProcess process, OnboardingStepType stepType, User actor);

    /** Reset a step back to PENDING (used on rejection so progress reflects the remaining work). */
    void markPending(OnboardingProcess process, OnboardingStepType stepType);

    /** Recompute {@code process.currentStep} as the first non-completed step (or VALIDATION when all done). */
    void refreshCurrentStep(OnboardingProcess process);

    /** Percentage in [0, 100] computed as completedSteps / totalSteps. */
    int computeProgressPercent(Long processId);
}
