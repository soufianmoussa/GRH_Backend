package com.example.sirh.entity.avancement;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import com.example.sirh.entity.agent.Agent;

@Entity
@Table(name = "avancements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvancementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    private LocalDate dateEffet;

    @Column(length = 20)
    private String echelle;

    @Column(length = 20)
    private String echelon;

    @Column(length = 200)
    private String motif;

    @Column(length = 50)
    private String indemResidence;

    @Column(length = 50)
    private String indemSujestion;

    @Column(length = 50)
    private String indemTechnicite;

    @Column(length = 50)
    private String indemEncadrement;

    @Column(length = 50)
    private String allocAdmin;
}