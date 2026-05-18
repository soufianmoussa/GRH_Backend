package com.example.sirh.modules.payroll.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrimeDto {

    private Long id;
    private Long agentId;
    private String agentNom;
    private String agentPrenom;
    private String agentMatricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private String codeCentre;
    private String temoinGeneral;

    private BigDecimal primeBase;
    private BigDecimal primeResponsabilite;
    private BigDecimal primeComplementaire;
    private BigDecimal primeForfaitaire;
    private BigDecimal primeFinCarriere;

    private BigDecimal montantPrimeNette;
    private BigDecimal montantPrimeBrute;
}