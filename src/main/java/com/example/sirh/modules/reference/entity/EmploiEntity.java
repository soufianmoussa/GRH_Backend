package com.example.sirh.modules.reference.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emploi")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmploiEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emploi", nullable = false)
    private String emploi;

    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "famille_emploi_id", nullable = false)
    private FamilleEmploiEntity familleEmploi;
}
