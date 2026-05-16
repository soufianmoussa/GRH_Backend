package com.example.sirh.modules.career.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "agent_echelons")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgentEchelonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String matricule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echelon_id", nullable = false)
    private EchelonEntity echelon;

}
