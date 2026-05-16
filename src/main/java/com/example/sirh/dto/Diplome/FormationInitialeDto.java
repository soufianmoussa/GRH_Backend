package com.example.sirh.dto.Diplome;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FormationInitialeDto {
    private Long id;
    private String code;
    private String libelle;
}
