package com.example.sirh.dto.SituationActuelle;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SituationActuelleDto {

    private Long id;
    private String matricule;
    private Integer ordre;
    private String structure;
    private String fonction;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String observation;
}