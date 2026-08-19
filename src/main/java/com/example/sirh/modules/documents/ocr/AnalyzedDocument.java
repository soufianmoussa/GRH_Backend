package com.example.sirh.modules.documents.ocr;

import java.util.Map;

/**
 * Résultat normalisé d'une analyse Azure Document Intelligence, indépendant du modèle utilisé.
 *
 * @param modelId       modèle Azure ayant produit le résultat (ex. {@code prebuilt-idDocument})
 * @param content       texte intégral reconnu sur le document (toujours renseigné)
 * @param fields        champs structurés extraits, valeur textuelle normalisée par nom de champ
 *                      (vide pour les modèles purement OCR comme {@code prebuilt-read})
 * @param confidences   confiance Azure [0..1] par champ structuré
 * @param confidence    confiance globale du document, si le modèle en fournit une
 */
public record AnalyzedDocument(
        String modelId,
        String content,
        Map<String, String> fields,
        Map<String, Double> confidences,
        Double confidence
) {
    public String field(String name) {
        return fields.get(name);
    }
}
