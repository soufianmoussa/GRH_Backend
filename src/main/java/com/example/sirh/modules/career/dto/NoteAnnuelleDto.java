package com.example.sirh.modules.career.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class NoteAnnuelleDto {

    private Long id;

    private String matricule;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    private Integer noteCP;
    private Integer noteEP;
    private Integer noteComport;
}
