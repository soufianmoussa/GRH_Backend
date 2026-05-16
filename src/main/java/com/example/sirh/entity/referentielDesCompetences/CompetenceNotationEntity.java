package com.example.sirh.entity.referentielDesCompetences;

import com.example.sirh.entity.agent.Agent;
import com.example.sirh.enums.NotationEnum;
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
