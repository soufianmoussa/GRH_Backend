package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OnboardingProcessRepository extends JpaRepository<OnboardingProcess, Long>,
        JpaSpecificationExecutor<OnboardingProcess> {
    Optional<OnboardingProcess> findByAgent_Id(Long agentId);
    boolean existsByAgent_Id(Long agentId);
    long countByStatus(OnboardingStatus status);
}
