package com.example.sirh.modules.onboarding.service.model;

import com.example.sirh.modules.onboarding.entity.OnboardingInvitation;

public record OnboardingInvitationDispatch(
        OnboardingInvitation invitation,
        String rawToken
) {
}
