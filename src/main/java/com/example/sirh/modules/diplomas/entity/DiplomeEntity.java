package com.example.sirh.modules.diplomas.entity;


import com.example.sirh.modules.agent.entity.Agent;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "diplomes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiplomeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    private LocalDate dateObtention;

    @Column(length = 100)
    private String niveau;

    @Column(length = 200)
    private String etablissement;

    @Column(length = 200)
    private String specialite;

    private String codePays;

    private String mention;

    @Column(precision = 5, scale = 2)
    private BigDecimal moyenne;
}
