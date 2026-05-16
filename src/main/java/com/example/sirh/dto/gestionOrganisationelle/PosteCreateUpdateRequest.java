package com.example.sirh.dto.gestionOrganisationelle;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PosteCreateUpdateRequest {

    @NotBlank(message = "Le code court du poste est obligatoire")
    private String codeCourt;

    private LocalDate dateCreation;

    @NotBlank(message = "Le libellé du poste est obligatoire")
    private String libelleDuPoste;

    private Long uniteStructurelleId;
    private Long fonctionId;
    private Long posteTravailId;
}
