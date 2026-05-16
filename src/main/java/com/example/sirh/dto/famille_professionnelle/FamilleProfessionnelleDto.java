package com.example.sirh.dto.famille_professionnelle;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleProfessionnelleDto {
    private Long id;
    private String famille;
    private String description;
}
