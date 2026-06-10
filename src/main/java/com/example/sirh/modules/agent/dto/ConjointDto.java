package com.example.sirh.modules.agent.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConjointDto {
    private Long id;

    // Longueurs alignées sur agent_conjoint → messages précis par champ.
    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String nom;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String prenom;

    private LocalDate dateNaissance;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String pays;

    @Size(max = 80, message = "maximum 80 caractères autorisés")
    private String profession;

    @Size(max = 20, message = "maximum 20 caractères autorisés")
    private String cin;

    @Size(max = 80, message = "maximum 80 caractères autorisés")
    private String lieu;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String nationalite;

    private LocalDate dateSituation;

    @Size(max = 20, message = "maximum 20 caractères autorisés")
    private String matricule;
}
