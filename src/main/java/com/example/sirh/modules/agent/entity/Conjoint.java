package com.example.sirh.modules.agent.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "agent_conjoint", uniqueConstraints = {
        @UniqueConstraint(name = "uk_conjoint_agent", columnNames = {"agent_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conjoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 50)
    private String nom;

    @Column(length = 50)
    private String prenom;

    private LocalDate dateNaissance;

    @Column(length = 50)
    private String pays;

    @Column(length = 80)
    private String profession;

    @Column(length = 20)
    private String cin;

    @Column(length = 80)
    private String lieu;

    @Column(length = 50)
    private String nationalite;

    private LocalDate dateSituation;

    @Column(length = 20)
    private String matricule;
}
