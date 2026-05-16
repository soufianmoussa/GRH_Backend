package com.example.sirh.modules.payroll.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrimeCreateUpdateRequest {

    @jakarta.validation.constraints.NotNull(message = "L'agent est obligatoire")
    private Long agentId;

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
