package com.example.sirh.modules.career.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "actes_visa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActeVisaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private com.example.sirh.modules.agent.entity.Agent agent;

    private LocalDate dateEffet;

    private String acte;
    private String typeActe;
    private String imputation;

    private String anneeVisa;
    private String numeroVisa;

    @Column(name = "date_envoiced")
    private LocalDate dateEnvoiCED;

    private LocalDate dateAncienneteAdmin;
    private LocalDate dateAncienneteCadre;
    private LocalDate dateAncienneteGrade;
    private LocalDate dateAncienneteEchelon;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String corpsActe;
}
