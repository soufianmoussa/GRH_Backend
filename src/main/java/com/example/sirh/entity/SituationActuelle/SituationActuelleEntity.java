package com.example.sirh.entity.SituationActuelle;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "situation_actuelle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SituationActuelleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String matricule;

    @Column(nullable = false)
    private String structure;

    private Integer ordre;
    private String fonction;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String observation;
}