package com.example.sirh.modules.agent.entity;

import com.example.sirh.modules.agent.enums.MatriculeStatus;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "matricules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatriculeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String matricule;

    private LocalDate dateRecrutement;

    private String domaine;
    private String sousDomaine;
    private String categorie;
    private String typeContrat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MatriculeStatus status = MatriculeStatus.DISPONIBLE;
}
