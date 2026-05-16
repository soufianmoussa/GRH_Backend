package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.enums.TypeAdresse;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "agent_adresse", indexes = {
        @Index(name = "idx_agent_adresse_agent", columnList = "agent_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Adresse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 30, nullable = false)
    private TypeAdresse type;

    @Column(length = 255)
    private String adresse;

    @Column(length = 10)
    private String codePostal;

    @Column(length = 80)
    private String localite;

    @Column(length = 50)
    private String ville;

    @Column(length = 50)
    private String pays;

    @Column(length = 20)
    private String telephone;
}
