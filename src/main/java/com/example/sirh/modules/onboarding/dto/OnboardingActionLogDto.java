package com.example.sirh.modules.onboarding.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingActionLogDto {
    private Long id;
    private Long actorUserId;
    private String action;
    private String metadataJson;
    private LocalDateTime createdAt;
}
