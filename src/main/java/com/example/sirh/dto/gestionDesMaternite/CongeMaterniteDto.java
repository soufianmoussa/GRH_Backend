package com.example.sirh.dto.gestionDesMaternite;

import com.example.sirh.enums.CategorieNaissance;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CongeMaterniteDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private LocalDate dateDeclarationEmployeur;
    private LocalDate dateAccouchementPrevue;
    private LocalDate dateAccouchementEffective;
    private LocalDate dateDeclarationAutorite;

    private CategorieNaissance categorieNaissance;
}
