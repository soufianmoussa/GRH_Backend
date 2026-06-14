package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.onboarding.dto.*;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.service.model.OnboardingInvitationDispatch;

public interface OnboardingInvitationService {
    OnboardingInvitationDispatch createInvitation(OnboardingProcess process, User invitedUser, String email, User createdBy);
    InvitationStatusDto resendInvitation(Long onboardingId, User currentUser);
    InvitationStatusDto getInvitationStatus(Long onboardingId);

    /** Annule (révoque) l'invitation en attente d'un dossier non encore activé. */
    InvitationStatusDto cancelInvitation(Long onboardingId, User currentUser);

    /** Corrige l'email destinataire d'une invitation non activée puis renvoie un nouveau lien. */
    InvitationStatusDto updateInvitationEmail(Long onboardingId, String email, User currentUser);
    InvitationValidationResponse validate(InvitationValidationRequest request);
    InvitationActivationResponse activate(InvitationActivationRequest request);
}
