package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingActionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OnboardingActionLogRepository extends JpaRepository<OnboardingActionLog, Long> {
    List<OnboardingActionLog> findByProcess_IdOrderByCreatedAtDesc(Long processId);
}
