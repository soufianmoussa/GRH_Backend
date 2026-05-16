package com.example.sirh.dto.ConsultationFormations;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private String intituleStage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String intituleFormation;
    private String certificateUrl;
    private String certificateFileName;
}
