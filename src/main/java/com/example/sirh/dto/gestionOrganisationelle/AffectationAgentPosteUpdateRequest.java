package com.example.sirh.dto.gestionOrganisationelle;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffectationAgentPosteUpdateRequest {

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String motif;
}
