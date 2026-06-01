package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingStep;
import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OnboardingStepRepository extends JpaRepository<OnboardingStep, Long> {
    List<OnboardingStep> findByProcess_IdOrderByIdAsc(Long processId);

    Optional<OnboardingStep> findByProcess_IdAndStepType(Long processId, OnboardingStepType stepType);

    long countByProcess_IdAndStatus(Long processId, OnboardingStepStatus status);

    long countByProcess_Id(Long processId);
}
