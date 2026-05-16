package com.example.sirh.entity.distinctionsHonorifiques;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "distinction_honorifique")
@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DistinctionHonorifique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matricule;

    @Column(name = "date_effet")
    private LocalDate dateEffet;

    @Column(nullable = false)
    private String distinction;
}