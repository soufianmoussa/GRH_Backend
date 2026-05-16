package com.example.sirh.modules.leave.entity;

import com.example.sirh.modules.leave.enums.CategorieNaissance;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.example.sirh.modules.agent.entity.Agent;
import java.time.LocalDate;

@Entity
@Table(name = "conges_maternite")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CongeMaternite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private LocalDate dateDeclarationEmployeur;
    private LocalDate dateAccouchementPrevue;
    private LocalDate dateAccouchementEffective;
    private LocalDate dateDeclarationAutorite;

    @Enumerated(EnumType.STRING)
    private CategorieNaissance categorieNaissance;
}
