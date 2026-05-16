package com.example.sirh.modules.payroll.dto;

import java.time.LocalDate;

public record UserDto(
        String matricule,
        LocalDate dateTutorat,
        Integer numEnfant,
        String nom,
        String prenom,
        String sexe,
        LocalDate dateNaissance,
        String nomArabeTuteur,
        String prenomArabeTuteur,
        String cin,
        String numPprTuteur,
        String rueTuteur,
        String codePostalTuteur,
        String villeTuteur,
        String codePaysTuteur
) {}
