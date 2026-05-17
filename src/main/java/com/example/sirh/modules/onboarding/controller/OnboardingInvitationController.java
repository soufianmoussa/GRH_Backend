package com.example.sirh.modules.onboarding.controller;

import com.example.sirh.modules.onboarding.dto.InvitationActivationRequest;
import com.example.sirh.modules.onboarding.dto.InvitationActivationResponse;
import com.example.sirh.modules.onboarding.dto.InvitationValidationRequest;
import com.example.sirh.modules.onboarding.dto.InvitationValidationResponse;
import com.example.sirh.modules.onboarding.service.OnboardingInvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/onboarding-invitations")
@RequiredArgsConstructor
public class OnboardingInvitationController {

    private final OnboardingInvitationService invitationService;

    @PostMapping("/validate")
    public InvitationValidationResponse validate(@Valid @RequestBody InvitationValidationRequest request) {
        return invitationService.validate(request);
    }

    @PostMapping("/activate")
    public InvitationActivationResponse activate(@Valid @RequestBody InvitationActivationRequest request) {
        return invitationService.activate(request);
    }
}
