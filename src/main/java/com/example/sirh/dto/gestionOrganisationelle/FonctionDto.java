package com.example.sirh.dto.gestionOrganisationelle;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FonctionDto {
    private Long id;
    private String code;
    private String libelle;
    private LocalDate dateCreation;
    private LocalDate dateFin;
}
