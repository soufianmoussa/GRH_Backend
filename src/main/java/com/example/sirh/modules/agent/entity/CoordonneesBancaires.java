package com.example.sirh.modules.agent.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "agent_coordonnees_bancaires", uniqueConstraints = {
        @UniqueConstraint(name = "uk_coord_bancaires_agent", columnNames = {"agent_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordonneesBancaires {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 80)
    private String banque;

    @Column(length = 34)
    private String compte;

    @Column(length = 34)
    private String iban;

    @Column(length = 20)
    private String rib;

    private LocalDate dateOuverture;

    private LocalDate dateValidite;
}
