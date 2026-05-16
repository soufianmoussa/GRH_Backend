package com.example.sirh.dto.notesAnnuelles;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class NoteAnnuelleCreateUpdateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private Integer noteCP;
    private Integer noteEP;
    private Integer noteComport;
}
