package com.example.sirh.modules.onboarding.dto;

import com.example.sirh.modules.onboarding.enums.OnboardingStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingStepDto {
    private Long id;
    private String stepKey;
    private OnboardingStatus status;
    private Long completedById;
    private LocalDateTime completedAt;
}
