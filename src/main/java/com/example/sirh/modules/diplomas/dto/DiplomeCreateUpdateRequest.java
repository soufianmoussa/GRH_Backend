package com.example.sirh.modules.diplomas.dto;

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

    @jakarta.validation.constraints.NotBlank(message = "Le niveau est obligatoire")
    private String niveau;

    private String etablissement;
    private String specialite;
    private String codePays;
    private String mention;
    private BigDecimal moyenne;
}
