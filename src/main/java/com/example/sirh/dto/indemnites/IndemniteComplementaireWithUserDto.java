package com.example.sirh.dto.indemnites;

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