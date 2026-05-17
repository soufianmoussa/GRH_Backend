package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.*;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationDispatch;

public interface OnboardingInvitationService {
    OnboardingInvitationDispatch createInvitation(OnboardingProcess process, User invitedUser, String email, User createdBy);
    InvitationStatusDto resendInvitation(Long onboardingId, User currentUser);
    InvitationStatusDto getInvitationStatus(Long onboardingId);
    InvitationValidationResponse validate(InvitationValidationRequest request);
    InvitationActivationResponse activate(InvitationActivationRequest request);
}
