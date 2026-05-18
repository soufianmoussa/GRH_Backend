package com.example.sirh.modules.leave.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "jours_feries",
       uniqueConstraints = @UniqueConstraint(name = "uk_jour_ferie_date", columnNames = "date"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JourFerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 120)
    private String label;

    /** e.g. NATIONAL, RELIGIEUX */
    @Column(length = 30)
    private String type;

    /** If true, recurs every year on the same month/day. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean recurring = false;

    @Builder.Default
    @Column(name = "country_code", nullable = false, length = 5)
    private String countryCode = "MA";
}
