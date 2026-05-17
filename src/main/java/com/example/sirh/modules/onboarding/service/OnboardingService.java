package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface OnboardingService {
    Page<OnboardingDetailDto> findAll(Pageable pageable);
    OnboardingDetailDto findById(Long id);
    OnboardingDetailDto findMine(User currentUser);
    OnboardingDetailDto startAssisted(Long id, User currentUser);
    OnboardingDetailDto updateProfileAssisted(Long id, AgentCreateRequest request, User currentUser);
    OnboardingDetailDto updateMyProfile(AgentCreateRequest request, User currentUser);
    OnboardingDetailDto submit(Long id, User currentUser);
    OnboardingDetailDto submitMine(User currentUser);
    OnboardingDetailDto validateDocument(Long onboardingId, Long documentId, User currentUser);
    OnboardingDetailDto rejectDocument(Long onboardingId, Long documentId, String reason, User currentUser);
    OnboardingDetailDto uploadDocument(Long onboardingId, Long documentId, MultipartFile file, User currentUser);
    OnboardingDetailDto uploadMyDocument(Long documentId, MultipartFile file, User currentUser);
    OnboardingDetailDto validateOnboarding(Long id, User currentUser);
    OnboardingDetailDto rejectOnboarding(Long id, String reason, User currentUser);
    OnboardingDetailDto resendInvitation(Long id, User currentUser);
}
