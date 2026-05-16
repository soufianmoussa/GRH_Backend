package com.example.sirh.entity.MesCompetences;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "mes_competences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MesCompetencesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String matricule;
    @Column(nullable = false)
    private String competence;

    private String type;
    private String niveau;
    private LocalDate dateAcquisition;
    @Column(name = "date_derniere_miseajour")
    private LocalDate dateDerniereMiseAJour;
}