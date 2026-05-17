package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.enums.AgentStatus;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.modules.career.entity.GradeEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "agent")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matricule;

    private LocalDate dateTutorat;

    private Integer numEnfant;

    @Column(length = 50)
    private String nom;

    @Column(length = 50)
    private String prenom;

    @Column(length = 1)
    private String sexe;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private com.example.sirh.modules.agent.enums.SituationFamiliale situation;

    private LocalDate dateNaissance;

    @Column(length = 50)
    private String nomTuteurAr;

    @Column(length = 50)
    private String prenomTuteurAr;

    @Column(length = 20)
    private String cin;

    @Column(length = 20)
    private String pprTuteur;

    @Column(length = 255)
    private String adresse;

    @Column(length = 10)
    private String codePostal;

    @Column(length = 50)
    private String ville;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AgentStatus status = AgentStatus.INCOMPLETE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id")
    private GradeEntity grade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echelle_id")
    private EchelleEntity echelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echelon_id")
    private EchelonEntity echelon;

    public Agent(Long id, String matricule, LocalDate dateTutorat, Integer numEnfant,
                 String nom, String prenom, String sexe,
                 com.example.sirh.modules.agent.enums.SituationFamiliale situation,
                 LocalDate dateNaissance, String nomTuteurAr, String prenomTuteurAr,
                 String cin, String pprTuteur, String adresse, String codePostal, String ville) {
        this.id = id;
        this.matricule = matricule;
        this.dateTutorat = dateTutorat;
        this.numEnfant = numEnfant;
        this.nom = nom;
        this.prenom = prenom;
        this.sexe = sexe;
        this.situation = situation;
        this.dateNaissance = dateNaissance;
        this.nomTuteurAr = nomTuteurAr;
        this.prenomTuteurAr = prenomTuteurAr;
        this.cin = cin;
        this.pprTuteur = pprTuteur;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.ville = ville;
        this.status = AgentStatus.ACTIVE;
    }

}
