package com.example.sirh.modules.career.entity;

import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "niveau_diplome_id")
    private NiveauDiplomeEntity niveauDiplome;
}
