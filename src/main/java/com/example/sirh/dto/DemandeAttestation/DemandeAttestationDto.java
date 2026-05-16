package com.example.sirh.dto.DemandeAttestation;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeAttestationDto {
    private Long id;
    private String matricule;
    private String type;
    private String numero;
    private LocalDate dateCreation;
    private String statut;
}
