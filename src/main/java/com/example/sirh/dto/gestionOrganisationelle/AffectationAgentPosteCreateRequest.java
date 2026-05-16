package com.example.sirh.dto.gestionOrganisationelle;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffectationAgentPosteCreateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "Le poste est obligatoire")
    private Long posteId;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    private LocalDate dateFin;

    private String motif;
}
