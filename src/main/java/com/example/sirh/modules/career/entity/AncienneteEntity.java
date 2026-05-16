package com.example.sirh.modules.career.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import com.example.sirh.modules.agent.entity.Agent;

@Entity
@Table(name = "anciennetes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AncienneteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate admin;    // ancienneté administrative
    private LocalDate cadre;    // ancienneté cadre
    private LocalDate grade;    // ancienneté grade
    private LocalDate echelon;  // ancienneté échelon
}
