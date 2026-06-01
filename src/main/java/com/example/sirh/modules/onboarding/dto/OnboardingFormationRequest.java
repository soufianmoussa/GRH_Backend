package com.example.sirh.modules.onboarding.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingFormationRequest {
    private String intituleFormation;
    private String intituleStage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
}
