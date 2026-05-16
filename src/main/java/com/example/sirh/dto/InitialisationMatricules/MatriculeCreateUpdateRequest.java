package com.example.sirh.dto.InitialisationMatricules;

import com.example.sirh.enums.SituationFamiliale;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatriculeCreateUpdateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    private LocalDate dateRecrutement;

    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String typeContrat;
}
