package com.example.sirh.modules.agent.dto;

import java.time.LocalDate;



public record AgentDTO(
        Long id,
        String matricule,
        LocalDate dateTutorat,
        Integer numEnfant,
        String nom,
        String prenom,
        String sexe,
        LocalDate dateNaissance,
        String nomTuteurAr,
        String prenomTuteurAr,
        String cin,
        String pprTuteur,
        String adresse,
        String codePostal,
        String ville
) {}