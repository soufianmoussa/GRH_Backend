package com.example.sirh.modules.documents.ocr;

import lombok.*;

/**
 * Comparaison d'une information entre le document scanné et la valeur attendue,
 * telle qu'affichée ligne à ligne à l'administrateur.
 *
 * <p>Sérialisé tel quel dans les DTO exposés au frontend et persisté en JSON dans la
 * colonne de détail de vérification : la forme des champs fait partie du contrat.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentFieldCheck {

    /** Clé technique du champ (ex. {@code cin}, {@code rib}, {@code dateDebut}). */
    private String field;

    /** Libellé affiché ("Numéro CIN", "RIB demandé", "Date de début"). */
    private String label;

    /** Valeur attendue : donnée du SIRH ou valeur demandée dans le formulaire. */
    private String expected;

    /** Valeur lue sur le document ({@code null} lorsque le statut est {@code MISSING}). */
    private String extracted;

    /** {@code MATCH}, {@code MISMATCH} ou {@code MISSING}. */
    private DocumentVerificationStatus status;
}
