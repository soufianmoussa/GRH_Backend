package com.example.sirh.modules.organization.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

/**
 * Requête de transfert atomique d'un agent d'un poste vers un autre :
 * clôture l'affectation active sur {@code fromPosteId} et en ouvre une
 * nouvelle sur {@code toPosteId}, dans une seule transaction.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferAffectationRequest {

    @NotNull(message = "L'agent est obligatoire")
    private Long agentId;

    @NotNull(message = "Le poste d'origine est obligatoire")
    private Long fromPosteId;

    @NotNull(message = "Le poste de destination est obligatoire")
    private Long toPosteId;

    @NotNull(message = "La date de transfert est obligatoire")
    private LocalDate dateTransfert;

    private String motif;
}
