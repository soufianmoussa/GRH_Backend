package com.example.sirh.dto.DemandeAttestation;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeAttestationCreateUpdateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    @NotBlank(message = "Le type d'attestation est obligatoire")
    private String type;

    private String numero;
    private LocalDate dateCreation;
    private String statut;
}
