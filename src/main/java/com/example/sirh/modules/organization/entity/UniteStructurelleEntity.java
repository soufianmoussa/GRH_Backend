package com.example.sirh.modules.organization.entity;

import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@Table(name = "unites_structurelles")
@AllArgsConstructor
@NoArgsConstructor
public class UniteStructurelleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 8)
    private String code;

    @Column(length = 12)
    private String abreviation;

    @Column(length = 40)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeUniteStructurelle type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private UniteStructurelleEntity parent;

    /** Date d'archivage ; {@code null} = unité active. */
    @Column(name = "date_archive")
    private LocalDate dateArchive;
}