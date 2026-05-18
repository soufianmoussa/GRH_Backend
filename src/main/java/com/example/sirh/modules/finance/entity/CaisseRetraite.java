package com.example.sirh.modules.finance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "caisse_retraite")
@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CaisseRetraite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matricule;

    private LocalDate dateAffiliation;

    private String caisseCotisation;

    private String numeroAssurance;
}