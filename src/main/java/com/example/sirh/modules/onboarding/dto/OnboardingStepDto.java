package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.onboarding.enums.OnboardingStepStatus;
import com.example.sirh.modules.onboarding.enums.OnboardingStepType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingStepDto {
    private Long id;
    private OnboardingStepType stepType;
    private OnboardingStepStatus status;
    private Long completedById;
    private LocalDateTime completedAt;

    /**
     * Legacy alias for clients that still read {@code stepKey}.
     * Kept until the frontend slice migrates to {@code stepType}.
     * TODO(post-release): the Slice 3 frontend already reads {@code stepType};
     * drop this method once one release cycle confirms no external consumer
     * relies on the old field name.
     */
    @Deprecated
    public String getStepKey() {
        return stepType == null ? null : stepType.name();
    }
}
