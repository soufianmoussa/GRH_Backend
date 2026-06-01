package com.example.sirh.modules.agent.dto;

import com.example.sirh.modules.agent.dto.MatriculeDto;
import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.dto.GradeDto;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Réponse complète d'un agent : identité + matricule lié + toutes les sous-entités.
 * Utilisée pour consultation et pré-remplissage du stepper en mode édition.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentFullDto {
    private Long id;

    private MatriculeDto matricule;
    private AgentStatus status;
    private GradeDto grade;
    private EchelleDto echelle;
    private EchelonDto echelon;

    private String nom;
    private String prenom;
    private String cin;
    private String sexe;
    private com.example.sirh.modules.agent.enums.SituationFamiliale situation;
    private LocalDate dateNaissance;
    private String nomTuteurAr;
    private String prenomTuteurAr;
    private String pprTuteur;
    private LocalDate dateTutorat;
    private Integer numEnfant;

    private List<AdresseDto> adresses;
    private CoordonneesBancairesDto coordonneesBancaires;
    private CoordonneesProfessionnellesDto coordonneesProfessionnelles;
    private ConjointDto conjoint;
    private List<EnfantDto> enfants;
}
