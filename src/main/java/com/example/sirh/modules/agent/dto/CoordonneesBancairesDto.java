package com.example.sirh.modules.agent.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordonneesBancairesDto {
    private Long id;

    // Longueurs alignées sur agent_coordonnees_bancaires (banque 80, compte/iban 34, rib 24).
    @Size(max = 80, message = "maximum 80 caractères autorisés")
    private String banque;

    @Size(max = 34, message = "maximum 34 caractères autorisés")
    private String compte;

    @Size(min = 15, max = 34, message = "doit comporter entre 15 et 34 caractères")
    private String iban;

    // RIB marocain : 24 chiffres (colonne élargie à 24 par migration V20260610120000).
    @Size(max = 24, message = "maximum 24 caractères autorisés")
    private String rib;
    private LocalDate dateOuverture;
    private LocalDate dateValidite;
}
