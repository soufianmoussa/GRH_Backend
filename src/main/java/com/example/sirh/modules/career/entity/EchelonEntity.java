package com.example.sirh.modules.career.entity;

import com.example.sirh.modules.career.entity.EchelleEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "situation_echelons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EchelonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 10)
    private String echelon;

    @Column(length = 300)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "echelle_id")
    private EchelleEntity echelle;
}
