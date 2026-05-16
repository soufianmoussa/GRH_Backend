package com.example.sirh.modules.leave.dto;


import com.example.sirh.modules.leave.enums.CategorieNaissance;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CongeMaterniteCreateUpdateRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private LocalDate dateDeclarationEmployeur;
    private LocalDate dateAccouchementPrevue;
    private LocalDate dateAccouchementEffective;
    private LocalDate dateDeclarationAutorite;

    private CategorieNaissance categorieNaissance;
}

