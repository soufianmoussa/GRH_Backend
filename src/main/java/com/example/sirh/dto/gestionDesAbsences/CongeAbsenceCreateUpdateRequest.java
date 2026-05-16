package com.example.sirh.dto.gestionDesAbsences;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CongeAbsenceCreateUpdateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    @NotNull(message = "La dateDebut est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La dateFin est obligatoire")
    private LocalDate dateFin;

    @NotBlank(message = "La categorieAbsence est obligatoire")
    private String categorieAbsence;

    private Integer duree;
}
