package com.example.sirh.modules.agent.entity;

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

}