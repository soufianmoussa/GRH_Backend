package com.example.sirh.modules.career.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "situation_echelle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 10)
    private String echelle;

    @Column(length = 300)
    private String description;

    @Column(name = "niveau_diplome", length = 100)
    private String niveauDiplome;
}
