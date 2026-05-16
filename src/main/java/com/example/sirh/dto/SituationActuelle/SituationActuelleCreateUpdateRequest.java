package com.example.sirh.dto.SituationActuelle;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SituationActuelleCreateUpdateRequest {

    @NotNull(message = "L'ordre est obligatoire")
    private Integer ordre;
    private String matricule;
    private String structure;
    private String fonction;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String observation;
}