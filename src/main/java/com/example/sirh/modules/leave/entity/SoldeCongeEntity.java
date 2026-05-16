package com.example.sirh.modules.leave.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.enums.LeaveType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "soldes_conges", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_solde_agent_annee_type",
                columnNames = {"agent_id", "annee", "type_conge"}
        )
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SoldeCongeEntity {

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

    @Column(nullable = false)
    private Integer joursBase;

    @Builder.Default
    @Column(nullable = false)
    private Integer joursReportes = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer joursAjustement = 0;

    private LocalDate ouvertLe;

    @Builder.Default
    @Column(nullable = false)
    private Boolean premierAnneeEligible = false;
}
