package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.SituationFamiliale;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnfantDto {
    private Long id;

    // Longueurs alignées sur agent_enfant (nom/prenom/niveau_scolaire = 50).
    @NotBlank(message = "est obligatoire")
    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String nom;

    @NotBlank(message = "est obligatoire")
    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String prenom;

    @PastOrPresent(message = "ne peut pas être dans le futur")
    private LocalDate dateNaissance;

    private String sexe;
    private SituationFamiliale situation;

    @Size(max = 50, message = "maximum 50 caractères autorisés")
    private String niveauScolaire;
}
