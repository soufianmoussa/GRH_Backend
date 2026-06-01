package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.dto.GradeDto;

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
        String ville,
        AgentStatus status,
        GradeDto grade,
        EchelleDto echelle,
        EchelonDto echelon
) {
    public AgentDTO(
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
    ) {
        this(id, matricule, dateTutorat, numEnfant, nom, prenom, sexe, dateNaissance,
                nomTuteurAr, prenomTuteurAr, cin, pprTuteur, adresse, codePostal, ville,
                null, null, null, null);
    }
}
