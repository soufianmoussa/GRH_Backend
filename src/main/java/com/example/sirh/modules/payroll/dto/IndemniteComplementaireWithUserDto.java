package com.example.sirh.modules.payroll.dto;

import java.time.LocalDate;

public record IndemniteComplementaireWithUserDto(
        Long id,
        Long agentId,
        String agentMatricule,
        String agentNom,
        String agentPrenom,
        String rubrique,
        double montantRubrique,
        double nombre,
        String uniteTempsMesure,
        LocalDate dateOrigine,
        UserDto user
) {}