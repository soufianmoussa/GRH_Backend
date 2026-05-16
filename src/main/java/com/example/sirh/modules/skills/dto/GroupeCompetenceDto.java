package com.example.sirh.modules.skills.dto;


import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class GroupeCompetenceDto {
    private Long id;
    private String name;
    private String description;
}
