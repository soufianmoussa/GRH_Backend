package com.example.sirh.modules.leave.dto;


import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CongeAbsenceDto {

    private Long id;

    private String matricule;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String categorieAbsence;
    private Integer duree;
}
