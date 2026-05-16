package com.example.sirh.entity.referentielDesCompetences;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competences")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String competence;

    @Column(length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "groupe_id", nullable = false)
    private GroupeCompetenceEntity groupe;
}
