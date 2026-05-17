package com.example.sirh.modules.agent.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Requête composite de création / mise à jour d'un agent via le wizard RH.
 * Porte les informations identité + 5 sous-entités normalisées.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentCreateRequest {

    /**
     * Null à la création (le matricule est créé en même temps depuis les champs
     * ci-dessous) ; renseigné en édition pour identifier le matricule existant.
     */
    private Long matriculeId;

    // --- Saisie du matricule (utilisé à la création si matriculeId == null) ---
    private String matricule;
    private LocalDate dateRecrutement;
    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String typeContrat;
    private Long posteId;
    private Long gradeId;
    private Long echelleId;
    private Long echelonId;
    private String email;
    private String telephone;

    // --- Identité ---
    @NotBlank(message = "est obligatoire")
    @Size(max = 100, message = "ne doit pas dépasser 100 caractères")
    private String nom;

    @NotBlank(message = "est obligatoire")
    @Size(max = 100, message = "ne doit pas dépasser 100 caractères")
    private String prenom;

    @NotBlank(message = "est obligatoire")
    @Size(min = 4, max = 20, message = "doit comporter entre 4 et 20 caractères")
    private String cin;

    @Pattern(regexp = "^(M|F)?$", message = "doit être \"M\" (masculin) ou \"F\" (féminin)")
    private String sexe;

    private com.example.sirh.modules.agent.enums.SituationFamiliale situation;

    @Past(message = "ne peut pas être dans le futur")
    private LocalDate dateNaissance;

    private String nomTuteurAr;
    private String prenomTuteurAr;
    private String pprTuteur;
    private LocalDate dateTutorat;
    private Integer numEnfant;

    // --- Sous-entités ---
    @Valid
    private List<AdresseDto> adresses;

    @Valid
    private CoordonneesBancairesDto coordonneesBancaires;

    @Valid
    private CoordonneesProfessionnellesDto coordonneesProfessionnelles;

    @Valid
    private ConjointDto conjoint;

    @Valid
    private List<EnfantDto> enfants;
}
