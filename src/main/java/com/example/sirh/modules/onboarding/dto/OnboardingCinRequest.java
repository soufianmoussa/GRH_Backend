package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingCinRequest {

    @NotBlank(message = "Le numero CIN est obligatoire")
    @Size(min = 4, max = 20, message = "Le numero CIN doit comporter entre 4 et 20 caracteres")
    private String numero;

    private LocalDate dateDelivrance;
    private LocalDate dateExpiration;

    @Size(max = 150, message = "Le lieu de delivrance ne doit pas depasser 150 caracteres")
    private String lieuDelivrance;
}
