package com.example.sirh.modules.onboarding.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingDiplomeRequest {
    private LocalDate dateObtention;
    private String niveau;
    private String etablissement;
    private String specialite;
    private String codePays;
    private String mention;
    private BigDecimal moyenne;
}
