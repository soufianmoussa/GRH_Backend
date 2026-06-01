package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;
import com.example.sirh.modules.onboarding.enums.OnboardingInvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface OnboardingInvitationRepository extends JpaRepository<OnboardingInvitation, Long> {
    boolean existsByTokenHash(String tokenHash);
    Optional<OnboardingInvitation> findByTokenHash(String tokenHash);
    List<OnboardingInvitation> findByProcess_IdAndStatusIn(Long processId, Collection<OnboardingInvitationStatus> statuses);
    Optional<OnboardingInvitation> findFirstByProcess_IdOrderByCreatedAtDesc(Long processId);
    int countByProcess_Id(Long processId);
}
