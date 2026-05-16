package com.example.sirh.dto.referentielDesCompetences;


import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CompetenceDto {
    private Long id;
    private String competence;
    private String description;

    private Long groupeId;
    private String groupeName;
}
