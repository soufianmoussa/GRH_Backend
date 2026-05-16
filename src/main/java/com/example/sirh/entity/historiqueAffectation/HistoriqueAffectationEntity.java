package com.example.sirh.entity.historiqueAffectation;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "historique_affectation",
        indexes = {
                @Index(name = "idx_hist_aff_matricule", columnList = "matricule"),
                @Index(name = "idx_hist_aff_date_effet", columnList = "date_effet")
        }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "matricule", nullable = false, length = 30)
    private String matricule;

    @Column(name = "date_effet", nullable = false)
    private LocalDate dateEffet;

    @Column(name = "ancienne_imp_budg", length = 60)
    private String ancienneImpBudg;

    @Column(name = "ancienne_localite", length = 120)
    private String ancienneLocalite;

    @Column(name = "nouvelle_imp_budg", length = 60)
    private String nouvelleImpBudg;

    @Column(name = "nouvelle_localite", length = 120)
    private String nouvelleLocalite;
}