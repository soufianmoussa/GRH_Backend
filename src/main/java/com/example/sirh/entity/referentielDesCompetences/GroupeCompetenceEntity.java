package com.example.sirh.entity.referentielDesCompetences;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "groupes_competences")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupeCompetenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String name;

    @Column(length = 500)
    private String description;
}
