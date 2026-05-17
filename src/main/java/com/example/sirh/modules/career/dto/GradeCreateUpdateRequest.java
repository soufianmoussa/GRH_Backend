package com.example.sirh.modules.career.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeCreateUpdateRequest {

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 60, message = "Le code ne doit pas depasser 60 caracteres")
    private String code;

    @NotBlank(message = "Le libelle est obligatoire")
    @Size(max = 180, message = "Le libelle ne doit pas depasser 180 caracteres")
    private String libelle;

    @Size(max = 500, message = "La description ne doit pas depasser 500 caracteres")
    private String description;

    private String cadre;
    private String corps;
    private String administration;

    @Builder.Default
    private Boolean active = true;
}
