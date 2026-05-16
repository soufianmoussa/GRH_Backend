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
    private String banque;
    private String compte;

    @Size(min = 15, max = 34, message = "doit comporter entre 15 et 34 caractères")
    private String iban;

    @Size(max = 30, message = "ne doit pas dépasser 30 caractères")
    private String rib;
    private LocalDate dateOuverture;
    private LocalDate dateValidite;
}
