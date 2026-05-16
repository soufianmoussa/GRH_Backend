package com.example.sirh.entity.notesAnnuelles;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "notes_annuelles")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class NoteAnnuelleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String matricule;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @Column(name = "notecp")
    private Integer noteCP;

    @Column(name = "noteep")
    private Integer noteEP;
    private Integer noteComport;
}
