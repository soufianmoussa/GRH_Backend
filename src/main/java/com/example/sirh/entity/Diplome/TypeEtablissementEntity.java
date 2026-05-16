package com.example.sirh.entity.Diplome;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "types_etablissement")
@AllArgsConstructor
@NoArgsConstructor
public class TypeEtablissementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String libelle;
}
