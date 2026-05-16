package com.example.sirh.modules.agent.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "agent_coordonnees_pro", uniqueConstraints = {
        @UniqueConstraint(name = "uk_coord_pro_agent", columnNames = {"agent_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordonneesProfessionnelles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(length = 120)
    private String emailPro;

    @Column(length = 20)
    private String telFixe;

    @Column(length = 20)
    private String telPortable;

    @Column(length = 80)
    private String bureau;
}
