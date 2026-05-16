package com.example.sirh.modules.reference.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleEmploiDto {
    private Long id;
    private String famillesEmploi;
    private String description;
}
