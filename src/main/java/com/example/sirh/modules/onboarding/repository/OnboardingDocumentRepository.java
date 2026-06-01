package com.example.sirh.modules.onboarding.repository;

import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OnboardingDocumentRepository extends JpaRepository<OnboardingDocument, Long> {
    List<OnboardingDocument> findByProcess_IdOrderByIdAsc(Long processId);
    boolean existsByProcess_IdAndRequiredTrueAndStoredFileIsNull(Long processId);
    boolean existsByProcess_IdAndRequiredTrueAndStatusNot(Long processId, OnboardingDocumentStatus status);
    boolean existsByProcess_IdAndRequiredTrueAndStatus(Long processId, OnboardingDocumentStatus status);
}
