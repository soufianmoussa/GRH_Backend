package com.example.sirh.modules.payroll.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "indemnites_complementaires")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndemniteComplementaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private com.example.sirh.modules.agent.entity.Agent agent;

    @Column(name = "rubrique")
    private String rubrique;

    @Column(name = "montant_rubrique")
    private double montantRubrique;

    @Column(name = "nombre")
    private double nombre;

    @Column(name = "unite_temps_mesure")
    private String uniteTempsMesure;

    @Column(name = "date_origine")
    private LocalDate dateOrigine;
}
