package com.example.sirh.modules.diplomas.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiplomeDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private LocalDate dateObtention;

    private NiveauDiplomeDto niveau;
    private EtablissementDto etablissement;
    private SpecialiteDto specialite;
    private String codePays;
    private String mention;
    private BigDecimal moyenne;
    private String scanUrl;
    private String scanFileName;
}
