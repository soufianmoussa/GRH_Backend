package com.example.sirh.entity.Diplome;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "niveaux_diplome")
@AllArgsConstructor
@NoArgsConstructor
public class NiveauDiplomeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String libelle;
}
