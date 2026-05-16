package com.example.sirh.entity.echelle;

import com.example.sirh.entity.Diplome.NiveauDiplomeEntity;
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
