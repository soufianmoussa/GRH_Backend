package com.example.sirh.modules.diplomas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "etablissements")
@AllArgsConstructor
@NoArgsConstructor
public class EtablissementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String libelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_etab_id")
    private TypeEtablissementEntity typeEtab;
}
