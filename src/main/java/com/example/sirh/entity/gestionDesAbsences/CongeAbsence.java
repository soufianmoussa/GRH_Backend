package com.example.sirh.entity.gestionDesAbsences;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "conges_absence")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CongeAbsence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "matricule")
    private String matricule;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;
    @Column(name = "duree")
    private Integer duree;

    @Column(name = "categorie_absence")
    private String categorieAbsence;
}