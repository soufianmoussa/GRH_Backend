package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OnboardingStepRepository extends JpaRepository<OnboardingStep, Long> {
    List<OnboardingStep> findByProcess_IdOrderByIdAsc(Long processId);
}
