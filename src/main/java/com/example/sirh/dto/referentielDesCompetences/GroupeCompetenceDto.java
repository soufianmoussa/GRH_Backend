package com.example.sirh.dto.referentielDesCompetences;


import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class GroupeCompetenceDto {
    private Long id;
    private String name;
    private String description;
}
