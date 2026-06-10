package com.example.sirh.modules.career.entity;

import com.example.sirh.modules.career.enums.SanctionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Acte disciplinaire : sanction infligée à un agent (cf. {@link SanctionType}).
 *
 * <p>Sous-classe concrète de {@link AdministrativeAct} (discriminateur
 * {@code "SA"}). Les champs ci-dessous sont stockés comme colonnes nullables
 * de la table partagée {@code administrative_act}.
 */
@Entity
@DiscriminatorValue("SA")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Sanction extends AdministrativeAct {

    @Enumerated(EnumType.STRING)
    @Column(name = "sanction_type", length = 50)
    private SanctionType sanctionType;

    /** Degré de la sanction (1 ou 2), dérivé du type pour faciliter le filtrage. */
    @Column(name = "degre")
    private Integer degre;

    /** Date de la faute reprochée. */
    @Column(name = "date_faute")
    private LocalDate dateFaute;

    /** Réduction de traitement éventuelle (pourcentage), si applicable. */
    @Column(name = "reduction_traitement")
    private Double reductionTraitement;

    /** Date d'amnistie / d'effacement de la sanction, le cas échéant. */
    @Column(name = "date_amnistie")
    private LocalDate dateAmnistie;
}
