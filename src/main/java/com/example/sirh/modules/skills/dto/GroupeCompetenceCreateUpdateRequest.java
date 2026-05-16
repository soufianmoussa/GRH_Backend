package com.example.sirh.modules.skills.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class GroupeCompetenceCreateUpdateRequest {

    @NotBlank(message = "Le nom du groupe de compétence est obligatoire")
    private String name;

    private String description;
}