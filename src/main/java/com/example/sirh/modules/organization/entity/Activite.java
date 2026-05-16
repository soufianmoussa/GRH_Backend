package com.example.sirh.modules.organization.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "activite")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Activite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "designation_objet", nullable = false, length = 100)
    private String designationObjet;

    @Column(length = 255)
    private String description;

    @Column(name = "ordre_affichage")
    private Integer ordreAffichage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_travail_id", nullable = false)
    private PosteTravail posteTravail;
}
