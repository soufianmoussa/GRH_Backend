package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "demandes_modification", indexes = {
        @Index(name = "idx_dm_agent", columnList = "agent_id"),
        @Index(name = "idx_dm_statut", columnList = "statut"),
        @Index(name = "idx_dm_type", columnList = "type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeModification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeModification type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutModification statut;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    private LocalDateTime dateTraitement;

    private String traitePar;

    @Column(length = 500)
    private String commentaireAdmin;

    @PrePersist
    void prePersist() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
        if (statut == null) statut = StatutModification.EN_ATTENTE;
    }
}
