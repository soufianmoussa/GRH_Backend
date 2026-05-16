package com.example.sirh.modules.agent.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import com.example.sirh.modules.agent.entity.Agent;

@Entity
@Table(name = "services_anterieurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceAnterieurEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate dateDebut;
    private LocalDate finValidite;

    @Column(length = 100)
    private String localite;

    @Column(length = 5)
    private String codePays;

    @Column(length = 150)
    private String activite;

    @Column(length = 50)
    private String typeContrat;

    @Column(length = 2)
    private String serviceValidable; // ex: "X" ou "."

    @Column(length = 50)
    private String grade;
}
