package com.example.sirh.modules.onboarding.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingInitializeRequest {

    private Long matriculeId;

    private String matricule;

    @NotNull(message = "La date de recrutement est obligatoire")
    private LocalDate dateRecrutement;

    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String typeContrat;
    private Long posteId;

    @NotNull(message = "Le grade est obligatoire")
    private Long gradeId;

    @NotNull(message = "L'echelle est obligatoire")
    private Long echelleId;

    @NotNull(message = "L'echelon est obligatoire")
    private Long echelonId;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'a pas un format valide")
    private String email;

    private String telephone;
}
