package com.example.sirh.entity.gestionOrganisationelle;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@Table(name = "fonctions")
@AllArgsConstructor
@NoArgsConstructor
public class FonctionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String libelle;

    private LocalDate dateCreation;

    private LocalDate dateFin;
}
