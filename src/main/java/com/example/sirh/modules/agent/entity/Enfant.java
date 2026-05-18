package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.enums.SituationFamiliale;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "agent_enfant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enfant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 50)
    private String nom;

    @Column(length = 50)
    private String prenom;

    private LocalDate dateNaissance;

    @Column(length = 1)
    private String sexe;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SituationFamiliale situation;

    @Column(length = 50)
    private String niveauScolaire;
}
