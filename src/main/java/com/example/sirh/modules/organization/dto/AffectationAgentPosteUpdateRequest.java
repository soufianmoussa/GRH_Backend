package com.example.sirh.modules.organization.dto;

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
