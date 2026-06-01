package com.example.sirh.modules.career.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeDto {
    private Long id;
    private String code;
    private String libelle;
    private String description;
    private String cadre;
    private String corps;
    private String administration;
    private boolean active;
}
