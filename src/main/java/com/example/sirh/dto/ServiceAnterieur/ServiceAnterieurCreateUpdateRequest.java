package com.example.sirh.dto.ServiceAnterieur;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceAnterieurCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate dateDebut;
    private LocalDate finValidite;

    private String localite;
    private String codePays;

    private String activite;
    private String typeContrat;
    private String serviceValidable;
    private String grade;
}
