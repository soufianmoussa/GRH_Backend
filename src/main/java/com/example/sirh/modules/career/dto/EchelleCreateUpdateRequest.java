package com.example.sirh.modules.career.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelleCreateUpdateRequest {

    @NotBlank(message = "L'echelle est obligatoire")
    private String echelle;

    private String description;

    private String niveauDiplome;

}
