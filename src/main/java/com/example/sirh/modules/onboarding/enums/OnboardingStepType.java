package com.example.sirh.modules.onboarding.enums;

import java.util.List;

/**
 * Canonical ordered steps of an onboarding process. The order returned by
 * {@link #ordered()} is the source of truth for progress computation.
 */
public enum OnboardingStepType {
    MATRICULE_ALLOCATION,
    ACCOUNT_ACTIVATION,
    PROFILE,
    DOCUMENTS,
    REVIEW,
    VALIDATION;

    private static final List<OnboardingStepType> ORDERED = List.of(
            MATRICULE_ALLOCATION,
            ACCOUNT_ACTIVATION,
            PROFILE,
            DOCUMENTS,
            REVIEW,
            VALIDATION
    );

    public static List<OnboardingStepType> ordered() {
        return ORDERED;
    }
}
