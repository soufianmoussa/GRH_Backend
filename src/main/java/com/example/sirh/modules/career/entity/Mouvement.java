package com.example.sirh.modules.career.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.enums.TypeActe;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "mouvement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mouvement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "date_effet", nullable = false)
    private LocalDate dateEffet;

    @Column(nullable = false)
    private String acte;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_acte", nullable = false, length = 2)
    private TypeActe typeActe;

    @Column(name = "date_fin_previsionnelle")
    private LocalDate dateFinPrevisionnelle;

    @Column(nullable = false)
    private boolean annule = false;
}