package com.example.sirh.modules.career.enums;

import lombok.Getter;

/**
 * Cycle de vie commun à tous les actes administratifs.
 *
 * <p>Calqué sur {@code LeaveStatus} (module leave) mais enrichi d'un vrai
 * workflow de validation. Transitions autorisées :
 * <pre>
 * BROUILLON → SOUMIS → EN_VALIDATION_RH → EN_VALIDATION_RESPONSABLE → VALIDE → APPLIQUE
 *          ↘ ANNULE          ↘ REJETE
 * </pre>
 * {@link #APPLIQUE}, {@link #REJETE} et {@link #ANNULE} sont des états terminaux.
 */
@Getter
public enum ActStatus {

    BROUILLON("Brouillon"),
    SOUMIS("Soumis"),
    EN_VALIDATION_RH("En validation RH"),
    EN_VALIDATION_RESPONSABLE("En validation responsable"),
    VALIDE("Validé"),
    APPLIQUE("Appliqué"),
    REJETE("Rejeté"),
    ANNULE("Annulé");

    private final String label;

    ActStatus(String label) {
        this.label = label;
    }

    /** Un acte dans un état terminal ne peut plus changer de statut. */
    public boolean isTerminal() {
        return this == APPLIQUE || this == REJETE || this == ANNULE;
    }
}
