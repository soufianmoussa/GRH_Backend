package com.example.sirh.modules.organization.entity;

import com.example.sirh.modules.organization.entity.PosteTravail;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "postes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PosteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 20, nullable = false)
    private String codeCourt;

    private LocalDate dateCreation;

    @Column(length = 100, nullable = false)
    private String libelleDuPoste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unite_id")
    private UniteStructurelleEntity uniteStructurelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fonction_id")
    private FonctionEntity fonction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poste_travail_id")
    private PosteTravail posteTravail;

    /** Date d'archivage ; {@code null} = poste actif. */
    @Column(name = "date_archive")
    private LocalDate dateArchive;
}