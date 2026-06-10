package com.example.sirh.modules.career.entity;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.enums.ActStatus;
import com.example.sirh.modules.documents.entity.StoredFile;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité abstraite commune à tous les actes administratifs.
 *
 * <p>Stratégie d'héritage {@code SINGLE_TABLE} : toutes les sous-classes
 * (Sanction, Détachement, …) partagent la table {@code administrative_act} et
 * sont distinguées par la colonne discriminante {@code type_acte}. Cela répond
 * à la demande « entité abstraite + entités spécifiques » sans multiplier les
 * tables ; les champs propres à chaque acte sont des colonnes nullables.
 *
 * <p>Remplace l'ancienne entité plate {@code Mouvement} en ajoutant un vrai
 * workflow ({@link ActStatus}), un numéro de décision, la pièce jointe (PDF) et
 * la traçabilité (audit).
 */
@Entity
@Table(name = "administrative_act", indexes = {
        @Index(name = "idx_admin_act_agent", columnList = "agent_id"),
        @Index(name = "idx_admin_act_status", columnList = "status"),
        @Index(name = "idx_admin_act_type", columnList = "type_acte")
})
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_acte", discriminatorType = DiscriminatorType.STRING, length = 2)
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class AdministrativeAct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ActStatus status;

    /** Numéro de décision généré automatiquement, ex. {@code SA/2026/0001}. */
    @Column(name = "numero_decision", length = 50)
    private String numeroDecision;

    /** Date de la décision officielle (renseignée à la validation). */
    @Column(name = "date_decision")
    private LocalDate dateDecision;

    /** Date de prise d'effet de l'acte. */
    @Column(name = "date_effet")
    private LocalDate dateEffet;

    /** Date de fin (prévisionnelle) — null pour les actes ponctuels. */
    @Column(name = "date_fin")
    private LocalDate dateFin;

    /** Exposé des motifs / commentaire de l'acte. */
    @Column(length = 1000)
    private String motif;

    @OneToMany(mappedBy = "administrativeAct", cascade = CascadeType.ALL, orphanRemoval = true)
    @lombok.Builder.Default
    private List<StoredFile> documents = new ArrayList<>();

    // ---- Audit / traçabilité ----
    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @Column(name = "last_modified_at")
    private LocalDateTime lastModifiedAt;

    @Column(name = "validated_by")
    private String validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;
}
