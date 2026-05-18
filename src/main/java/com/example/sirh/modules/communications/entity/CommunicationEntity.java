package com.example.sirh.modules.communications.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import com.example.sirh.modules.agent.entity.Agent;

@Entity
@Table(name = "communications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate dateRecrutement;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String telephoneDomicile;

    @Column(length = 30)
    private String fax;

    @Column(length = 30)
    private String gsm;
}
