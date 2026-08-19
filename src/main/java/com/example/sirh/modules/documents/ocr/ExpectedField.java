package com.example.sirh.modules.documents.ocr;

import java.time.LocalDate;

/**
 * Une information que l'on s'attend à retrouver sur un document.
 *
 * <p>Chaque module décrit ce qu'il veut vérifier ; le moteur de comparaison ne connaît rien
 * du métier. L'onboarding attend l'identité de la fiche agent, une demande de RIB attend le
 * compte saisi dans le formulaire, un certificat médical attend les dates du congé.</p>
 *
 * @param key        clé technique restituée telle quelle dans {@link DocumentFieldCheck}
 * @param label      libellé affiché à l'administrateur
 * @param value      valeur attendue, normalisée en texte (ISO pour une date)
 * @param azureField nom du champ structuré Azure à privilégier, ou {@code null} pour ne
 *                   chercher que dans le texte intégral (cas des modèles purement OCR)
 * @param kind       gouverne la comparaison : égalité textuelle souple ou égalité de date
 */
public record ExpectedField(
        String key,
        String label,
        String value,
        String azureField,
        Kind kind
) {
    public enum Kind {
        /** Comparaison textuelle insensible à la casse, aux accents et aux séparateurs. */
        TEXT,
        /** Comparaison de dates : tous les formats reconnus sur le document sont acceptés. */
        DATE
    }

    public static ExpectedField text(String key, String label, String value) {
        return new ExpectedField(key, label, value, null, Kind.TEXT);
    }

    /** Champ texte pour lequel Azure fournit une valeur structurée (modèle {@code prebuilt-idDocument}). */
    public static ExpectedField structured(String key, String label, String value, String azureField) {
        return new ExpectedField(key, label, value, azureField, Kind.TEXT);
    }

    public static ExpectedField date(String key, String label, LocalDate value) {
        return new ExpectedField(key, label, value == null ? null : value.toString(), null, Kind.DATE);
    }

    public boolean hasValue() {
        return value != null && !value.isBlank();
    }
}
