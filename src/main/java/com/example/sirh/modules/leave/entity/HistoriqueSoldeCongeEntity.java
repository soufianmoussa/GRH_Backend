package com.example.sirh.modules.leave.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.leave.enums.TypeOperationSoldeConge;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "historiques_soldes_conges", indexes = {
        @Index(name = "idx_hist_solde_agent", columnList = "agent_id"),
        @Index(name = "idx_hist_solde_agent_year", columnList = "agent_id, annee")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueSoldeCongeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(nullable = false)
    private Integer annee;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_conge", nullable = false, length = 30)
    private LeaveType typeConge;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_operation", nullable = false, length = 20)
    private TypeOperationSoldeConge typeOperation;

    @Column(name = "ancienne_valeur", nullable = false)
    private Integer ancienneValeur;

    @Column(nullable = false)
    private Integer variation;

    @Column(name = "nouvelle_valeur", nullable = false)
    private Integer nouvelleValeur;

    @Column(length = 500)
    private String commentaire;

    @CreationTimestamp
    @Column(name = "date_operation", nullable = false, updatable = false)
    private LocalDateTime dateOperation;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;
}
