package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.SituationFamiliale;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnfantDto {
    private Long id;

    @NotBlank(message = "est obligatoire")
    private String nom;

    @NotBlank(message = "est obligatoire")
    private String prenom;

    @PastOrPresent(message = "ne peut pas être dans le futur")
    private LocalDate dateNaissance;

    private String sexe;
    private SituationFamiliale situation;
    private String niveauScolaire;
}
