package com.example.sirh.dto.MesCompetences;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MesCompetencesDto {

    private Long id;
    private String matricule;
    private String competence;
    private String type;
    private String niveau;
    private LocalDate dateAcquisition;
    private LocalDate dateDerniereMiseAJour;
}