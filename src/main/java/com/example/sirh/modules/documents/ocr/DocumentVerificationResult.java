package com.example.sirh.modules.documents.ocr;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Issue d'une vérification OCR. Objet de valeur : le moteur ne persiste rien, chaque module
 * décide où ranger le verdict (ligne de revue d'onboarding, fichier stocké, demande…).
 *
 * @param status     verdict global, le plus sévère des verdicts unitaires
 * @param checks     comparaison ligne à ligne présentée à l'administrateur
 * @param confidence confiance Azure [0..1] sur l'extraction, si disponible
 * @param message    synthèse lisible du verdict
 * @param modelId    modèle Azure utilisé
 * @param extracted  champs structurés bruts extraits du document
 */
public record DocumentVerificationResult(
        DocumentVerificationStatus status,
        List<DocumentFieldCheck> checks,
        BigDecimal confidence,
        String message,
        String modelId,
        Map<String, String> extracted
) {
    public static DocumentVerificationResult error(String message) {
        return new DocumentVerificationResult(
                DocumentVerificationStatus.ERROR, List.of(), null, message, null, Map.of());
    }
}
