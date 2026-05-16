package com.example.sirh.modules.diplomas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "specialites")
@AllArgsConstructor
@NoArgsConstructor
public class SpecialiteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String libelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_initiale_id")
    private FormationInitialeEntity formationInitiale;
}
