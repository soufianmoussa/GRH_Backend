package com.example.sirh.modules.organization.entity;

import com.example.sirh.modules.agent.entity.Agent;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "responsables_unite")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponsableUniteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unite_id", nullable = false)
    private UniteStructurelleEntity unite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate dateDebut;

    private LocalDate dateFin;
}