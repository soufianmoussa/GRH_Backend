package com.example.sirh.modules.finance.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.sirh.modules.agent.entity.Agent;
import java.time.LocalDate;

@Entity
@Table(name = "prets_financiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PretFinancierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 100)
    private String typePret;        // ex: "Prêts onéreux"

    @Column(length = 150)
    private String conditions;      // ex: "90000DH"

    @Column(length = 50)
    private String numeroDossier;

    private LocalDate dateOctroi;
    private LocalDate dateFin;

    @Column(precision = 18, scale = 2)
    private BigDecimal montant;

    @Column(precision = 18, scale = 2)
    private BigDecimal mensualite;

    @Column(precision = 10, scale = 2)
    private BigDecimal taux;
}
