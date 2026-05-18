package com.example.sirh.modules.training.entity;

import com.example.sirh.modules.agent.entity.Agent;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "formations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 255)
    private String intituleStage;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    @Column(length = 255)
    private String intituleFormation;
}
