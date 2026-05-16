package com.example.sirh.dto.referentielDesCompetences;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CompetenceCreateUpdateRequest {

    @NotBlank(message = "Le nom de la compétence est obligatoire")
    private String competence;

    private String description;

    @NotNull(message = "Le groupe de compétence est obligatoire")
    private Long groupeId;
}
