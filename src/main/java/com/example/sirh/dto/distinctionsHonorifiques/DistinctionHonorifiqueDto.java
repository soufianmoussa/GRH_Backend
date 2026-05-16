package com.example.sirh.dto.distinctionsHonorifiques;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DistinctionHonorifiqueDto {

    private Long id;
    private String matricule;
    private LocalDate dateEffet;
    private String distinction;
}