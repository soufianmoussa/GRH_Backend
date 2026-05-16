package com.example.sirh.dto.Diplome;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TypeEtablissementCreateUpdateRequest {
    private String code;
    @NotBlank
    private String libelle;
}
