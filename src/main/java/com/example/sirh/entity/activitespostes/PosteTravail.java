package com.example.sirh.entity.activitespostes;

import com.example.sirh.entity.FamilleEtEmploi.EmploiEntity;
import com.example.sirh.entity.FamilleEtEmploi.FamilleEmploiEntity;
import com.example.sirh.entity.famille_professionnelle.FamilleProfessionnelleEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "poste_travail")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PosteTravail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "designation_objet", length = 40)
    private String designationObjet;

    @Column(length = 255)
    private String description;

    // --- FK relations for classification ---

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "famille_professionnelle_id")
    private FamilleProfessionnelleEntity familleProfessionnelleEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "famille_emploi_id")
    private FamilleEmploiEntity familleEmploiEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emploi_id")
    private EmploiEntity emploiEntity;

    // --- Activites: @OneToMany (owning side is Activite.posteTravail) ---

    @OneToMany(mappedBy = "posteTravail", fetch = FetchType.LAZY)
    private List<Activite> activites = new ArrayList<>();
}
