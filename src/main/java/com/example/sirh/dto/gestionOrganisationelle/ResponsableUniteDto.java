package com.example.sirh.dto.gestionOrganisationelle;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponsableUniteDto {

    private Long id;

    // IDs for logic
    private Long uniteId;
    private Long agentId;

    // Display fields for the frontend table
    private String uniteLibelle;
    private String uniteType;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;
}