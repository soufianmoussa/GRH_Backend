package com.example.sirh.dto.MesCompetences;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MesCompetencesCreateUpdateRequest {

    @NotBlank(message = "La compétence est obligatoire")
    private String competence;
    private String matricule;
    private String type;
    private String niveau;
    private LocalDate dateAcquisition;
    private LocalDate dateDerniereMiseAJour;
}