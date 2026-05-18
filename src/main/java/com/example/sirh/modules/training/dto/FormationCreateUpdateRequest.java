package com.example.sirh.modules.training.dto;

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
