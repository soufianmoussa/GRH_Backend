package com.example.sirh.dto.Echelon;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentEchelonCreateUpdateRequest {

    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    @NotNull(message = "L'echelon est obligatoire")
    private Long echelonId;

}
