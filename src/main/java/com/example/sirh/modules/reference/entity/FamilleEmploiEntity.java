package com.example.sirh.modules.reference.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "famille_emploi")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleEmploiEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "familles_emploi", nullable = false, unique = true)
    private String famillesEmploi;

    @Column(name = "description")
    private String description;
}
