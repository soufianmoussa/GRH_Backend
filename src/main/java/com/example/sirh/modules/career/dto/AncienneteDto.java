package com.example.sirh.modules.career.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AncienneteDto {

    private Long id;

    private Long agentId;
    private String agentMatricule;
    private String agentNom;
    private String agentPrenom;

    private LocalDate admin;
    private LocalDate cadre;
    private LocalDate grade;
    private LocalDate echelon;
}
