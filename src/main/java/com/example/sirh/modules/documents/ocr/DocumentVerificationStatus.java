package com.example.sirh.modules.documents.ocr;

/**
 * Verdict de la vérification OCR d'un document : confrontation des informations extraites par
 * Azure Document Intelligence aux données attendues (fiche agent, contenu d'une demande…).
 *
 * <p>Partagé par tous les modules qui font vérifier une pièce — onboarding, demandes de
 * modification (RIB, enfant) et justificatifs de congé.</p>
 *
 * <p>Ce verdict est <b>indicatif</b> : il éclaire la décision de l'administrateur mais ne la
 * remplace jamais. La validation, l'approbation ou le rejet restent manuels.</p>
 */
public enum DocumentVerificationStatus {

    /** Toutes les informations attendues ont été retrouvées et concordent. */
    MATCH,

    /** Au moins une information extraite contredit la donnée enregistrée dans le SIRH. */
    MISMATCH,

    /** Le document est lisible mais au moins une information attendue en est absente. */
    MISSING,

    /** Le service OCR n'a pas pu analyser le document (illisible, indisponible, hors délai). */
    ERROR,

    /** Type de document sans règle de comparaison : rien à confronter automatiquement. */
    UNSUPPORTED
}
