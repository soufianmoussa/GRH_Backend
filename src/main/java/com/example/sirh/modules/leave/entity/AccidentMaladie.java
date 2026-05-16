package com.example.sirh.modules.leave.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "accidents_maladie")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccidentMaladie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private com.example.sirh.modules.agent.entity.Agent agent;

    @Column(name = "categorie_maladie")
    private String categorieMaladie;

    @Column(name = "date_debut_arret")
    private String dateDebutArret;

    @Column(name = "date_fin_arret")
    private String dateFinArret;

    @Column(name = "date_notification")
    private String dateNotification;

    @Column(name = "caracteristique_arret")
    private String caracteristiqueArret;

    @Column(name = "num_conseil")
    private String numConseil;

    @Column(name = "date_conseil")
    private String dateConseil;

    @Column(name = "date_commission")
    private String dateCommission;
}
