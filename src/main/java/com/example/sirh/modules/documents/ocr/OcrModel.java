package com.example.sirh.modules.documents.ocr;

/**
 * Famille de modèle Azure à appliquer. Le nom exact du modèle reste configurable
 * ({@code azure.document-intelligence.*-model-id}) : seul le choix métier est fixé ici.
 */
public enum OcrModel {

    /** Pièce d'identité : renvoie des champs structurés (nom, prénom, numéro, date de naissance). */
    ID_DOCUMENT,

    /** Tout autre document : renvoie le texte intégral, dans lequel on cherche les valeurs attendues. */
    READ
}
