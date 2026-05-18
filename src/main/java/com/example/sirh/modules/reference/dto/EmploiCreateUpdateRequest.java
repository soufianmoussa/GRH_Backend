package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmploiCreateUpdateRequest {
    private String emploi;
    private String description;

    // obligatoire pour créer/mettre à jour un emploi
    private Long familleEmploiId;
}
