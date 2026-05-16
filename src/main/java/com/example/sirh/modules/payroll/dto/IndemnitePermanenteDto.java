package com.example.sirh.modules.payroll.dto;

import java.time.LocalDate;

public record IndemnitePermanenteDto(
        Long id,
        Long agentId,
        String agentMatricule,
        String agentNom,
        String agentPrenom,
        LocalDate dateDebutAttribution,
        LocalDate dateFinAttribution,
        String rubrique,
        double montantRubrique,
        double nombreTaux,
        String uniteTempsMesure
) {}