package com.example.sirh.modules.diplomas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FormationInitialeCreateUpdateRequest {
    private String code;
    @NotBlank
    private String libelle;
}
