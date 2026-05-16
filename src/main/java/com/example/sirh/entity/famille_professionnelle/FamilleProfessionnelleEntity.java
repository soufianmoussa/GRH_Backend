package com.example.sirh.entity.famille_professionnelle;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "famille_professionnelle")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FamilleProfessionnelleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "famille", nullable = false, unique = true, length = 120)
    private String famille;

    @Column(name = "description", length = 500)
    private String description;
}
