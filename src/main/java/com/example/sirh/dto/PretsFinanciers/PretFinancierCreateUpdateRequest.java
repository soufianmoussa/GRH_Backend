package com.example.sirh.dto.PretsFinanciers;


import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PretFinancierCreateUpdateRequest {


    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    private String typePret;
    private String conditions;
    private String numeroDossier;

    private LocalDate dateOctroi;
    private LocalDate dateFin;

    private BigDecimal montant;
    private BigDecimal mensualite;
    private BigDecimal taux;
}
