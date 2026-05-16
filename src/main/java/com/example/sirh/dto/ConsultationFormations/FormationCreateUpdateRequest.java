package com.example.sirh.dto.ConsultationFormations;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationCreateUpdateRequest {

    private String intituleStage;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String intituleFormation;
}
