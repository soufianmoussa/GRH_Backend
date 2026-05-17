package com.example.sirh.modules.onboarding.controller;

import com.example.sirh.modules.agent.dto.AgentCreateRequest;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.OnboardingDetailDto;
import com.example.sirh.modules.onboarding.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/me/onboarding")
@RequiredArgsConstructor
public class MyOnboardingController {

    private final OnboardingService onboardingService;

    @GetMapping
    public OnboardingDetailDto getMine(@AuthenticationPrincipal User currentUser) {
        return onboardingService.findMine(currentUser);
    }

    @PutMapping("/profile")
    public OnboardingDetailDto updateProfile(@Valid @RequestBody AgentCreateRequest request,
                                             @AuthenticationPrincipal User currentUser) {
        return onboardingService.updateMyProfile(request, currentUser);
    }

    @PostMapping(value = "/documents/{documentId}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OnboardingDetailDto uploadDocument(@PathVariable Long documentId,
                                              @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal User currentUser) {
        return onboardingService.uploadMyDocument(documentId, file, currentUser);
    }

    @PostMapping("/submit")
    public OnboardingDetailDto submit(@AuthenticationPrincipal User currentUser) {
        return onboardingService.submitMine(currentUser);
    }
}
