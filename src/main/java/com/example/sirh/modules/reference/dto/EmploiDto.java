package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmploiDto {
    private Long id;
    private String emploi;
    private String description;

    private Long familleEmploiId;
    private String famillesEmploi;
}
