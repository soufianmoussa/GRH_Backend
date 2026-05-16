package com.example.sirh.modules.skills.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.skills.enums.NotationEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competence_notations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"agent_id", "competence_id"})
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenceNotationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private CompetenceEntity competence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotationEnum notation;
}
