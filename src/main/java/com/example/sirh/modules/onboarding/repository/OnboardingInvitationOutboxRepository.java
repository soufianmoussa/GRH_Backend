package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingInvitationOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OnboardingInvitationOutboxRepository extends JpaRepository<OnboardingInvitationOutbox, Long> {
    long countByInvitation_Id(Long invitationId);
}
