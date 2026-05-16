package com.example.sirh.dto.gestionOrganisationelle;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseAffectationRequest {

    @NotNull(message = "La date de fin est obligatoire pour clôturer une affectation")
    private LocalDate dateFin;

    private String motif;
}
