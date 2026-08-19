package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.documents.ocr.DocumentFieldCheck;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;

import java.util.List;

/**
 * Vérification automatique des pièces d'onboarding : extraction OCR (Azure Document Intelligence)
 * puis confrontation aux données de l'agent enregistrées dans le SIRH.
 *
 * <p>Le résultat est purement consultatif : il est persisté sur la ligne de revue et présenté à
 * l'administrateur, qui conserve en toute circonstance la main pour valider ou rejeter.</p>
 */
public interface OnboardingDocumentOcrService {

    /** Vrai lorsque l'endpoint et la clé Azure sont provisionnés. */
    boolean isEnabled();

    /** Vrai si l'analyse doit être déclenchée automatiquement à la soumission du dossier. */
    boolean isAnalyzeOnSubmitEnabled();

    /** Vrai si ce type de document se prête à une comparaison automatique. */
    boolean isVerifiable(OnboardingDocument document);

    /**
     * Analyse le document et persiste le verdict sur la ligne de revue
     * (champs extraits, confiance, statut de vérification).
     */
    void analyze(OnboardingDocument document);

    /**
     * Analyse toutes les pièces vérifiables du dossier sans jamais faire échouer l'appelant :
     * chaque échec unitaire est enregistré en {@code ERROR} sur la ligne concernée.
     *
     * @return le nombre de documents effectivement analysés.
     */
    int analyzeAll(Long processId);

    /** Relit le détail de vérification persisté d'une ligne de revue (liste vide si jamais analysée). */
    List<DocumentFieldCheck> readChecks(OnboardingDocument document);
}
