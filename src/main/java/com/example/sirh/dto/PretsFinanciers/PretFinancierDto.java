package com.example.sirh.dto.PretsFinanciers;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PretFinancierDto {

    private Long id;

    private Long agentId;
    private String agentMatricule;
    private String agentNom;
    private String agentPrenom;
    private String typePret;
    private String conditions;
    private String numeroDossier;

    private LocalDate dateOctroi;
    private LocalDate dateFin;

    private BigDecimal montant;
    private BigDecimal mensualite;
    private BigDecimal taux;
}
