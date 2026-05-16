package com.example.sirh.dto.gestionOrganisationelle;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FonctionCreateUpdateRequest {

    @NotBlank(message = "Le code de la fonction est obligatoire")
    private String code;

    @NotBlank(message = "Le libellé de la fonction est obligatoire")
    private String libelle;

    private LocalDate dateCreation;
    private LocalDate dateFin;
}
