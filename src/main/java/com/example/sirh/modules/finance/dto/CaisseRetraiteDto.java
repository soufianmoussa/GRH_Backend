package com.example.sirh.modules.finance.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CaisseRetraiteDto {

    private Long id;
    private String matricule;
    private LocalDate dateAffiliation;
    private String caisseCotisation;
    private String numeroAssurance;
}