package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.MatriculeStatus;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatriculeDto {
    private Long id;

    private String matricule;
    private LocalDate dateRecrutement;

    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String typeContrat;

    private MatriculeStatus status;
}
