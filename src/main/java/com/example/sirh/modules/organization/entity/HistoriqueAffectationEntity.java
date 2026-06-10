package com.example.sirh.modules.organization.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "historique_affectation",
        indexes = {
                @Index(name = "idx_hist_aff_matricule", columnList = "matricule"),
                @Index(name = "idx_hist_aff_date_effet", columnList = "date_effet")
        }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class HistoriqueAffectationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "matricule", nullable = false, length = 30)
    private String matricule;

    @Column(name = "date_effet", nullable = false)
    private LocalDate dateEffet;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private MouvementType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    private StatutAffectation statut;

    @Column(name = "performed_by", length = 120)
    private String performedBy;

    @Column(name = "motif", length = 500)
    private String motif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ancien_poste_id")
    private PosteEntity ancienPoste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nouveau_poste_id")
    private PosteEntity nouveauPoste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ancienne_unite_id")
    private UniteStructurelleEntity ancienneUnite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nouvelle_unite_id")
    private UniteStructurelleEntity nouvelleUnite;

    @Column(name = "agent_nom_snapshot", length = 120)
    private String agentNomSnapshot;

    @Column(name = "agent_prenom_snapshot", length = 120)
    private String agentPrenomSnapshot;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ----- Legacy text columns (kept for back-compat / audit immutability) -----

    @Column(name = "ancienne_imp_budg", length = 60)
    private String ancienneImpBudg;

    @Column(name = "ancienne_localite", length = 120)
    private String ancienneLocalite;

    @Column(name = "nouvelle_imp_budg", length = 60)
    private String nouvelleImpBudg;

    @Column(name = "nouvelle_localite", length = 120)
    private String nouvelleLocalite;
}
