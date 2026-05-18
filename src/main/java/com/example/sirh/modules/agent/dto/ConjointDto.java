package com.example.sirh.modules.agent.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConjointDto {
    private Long id;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String pays;
    private String profession;
    private String cin;
    private String lieu;
    private String nationalite;
    private LocalDate dateSituation;
    private String matricule;
}
