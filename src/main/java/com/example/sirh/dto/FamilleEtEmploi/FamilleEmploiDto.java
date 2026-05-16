package com.example.sirh.dto.FamilleEtEmploi;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleEmploiDto {
    private Long id;
    private String famillesEmploi;
    private String description;
}
