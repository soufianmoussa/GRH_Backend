package com.example.sirh.modules.onboarding.dto;

import java.util.List;

/**
 * Read-only snapshot of the connected agent's onboarding, computed server-side from the
 * JWT-resolved agent and handed to the AI assistant so it can act as an onboarding copilot.
 *
 * <p>It deliberately carries only what the assistant needs to <em>guide and explain</em>
 * (status, step, what is missing, why submission is blocked, rejected documents and reasons)
 * — never any data outside the current agent's own onboarding.
 *
 * @param status           current {@code OnboardingStatus} (enum name).
 * @param currentStep      current {@code OnboardingStepType} (enum name), may be {@code null}.
 * @param progressPercent  progress in [0, 100].
 * @param completedSteps   step types already COMPLETED (enum names).
 * @param missingItems     human-readable required items still missing (empty = complete).
 * @param rejectedDocuments documents the admin rejected, with their reason.
 * @param rejectionReason  reason the whole dossier was rejected, if any.
 * @param canSubmit        whether the agent can submit right now.
 */
public record OnboardingAssistantContextDto(
        String status,
        String currentStep,
        int progressPercent,
        List<String> completedSteps,
        List<String> missingItems,
        List<RejectedDocument> rejectedDocuments,
        String rejectionReason,
        boolean canSubmit
) {
    /** A document rejected by the admin, with the rejection reason shown to the agent. */
    public record RejectedDocument(String title, String reason) {}
}
