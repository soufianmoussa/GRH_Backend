package com.example.sirh.entity.DemandeAttestation;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "demandes_attestations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeAttestationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String matricule;

    @Column(nullable = false, length = 150)
    private String type;

    @Column(length = 50)
    private String numero;

    private LocalDate dateCreation;

    @Column(length = 30)
    private String statut; // En attente, Validée, Traitée, Rejetée...
}
