package com.example.sirh.entity.famille_professionnelle;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "sous_famille",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_famille_sousfamille", columnNames = {"famille_professionnelle_id", "sous_famille"})
        }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SousFamilleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sous_famille", nullable = false, length = 120)
    private String sousFamille;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "famille_professionnelle_id", nullable = false)
    private FamilleProfessionnelleEntity familleProfessionnelle;
}
