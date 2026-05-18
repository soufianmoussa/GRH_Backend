package com.example.sirh.modules.diplomas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiplomeCreateUpdateRequest {

    @jakarta.validation.constraints.NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private LocalDate dateObtention;

    private Long niveauId;
    private Long etablissementId;
    private Long specialiteId;
    private String codePays;
    private String mention;
    private BigDecimal moyenne;
}
