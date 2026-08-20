package com.example.sirh.modules.documents.ocr;

import com.example.sirh.modules.documents.entity.StoredFile;

import java.util.List;

/**
 * Moteur de vérification documentaire, commun à tous les modules.
 *
 * <p>Il fait une seule chose : lire un document stocké, en extraire les informations via Azure
 * Document Intelligence, puis les confronter à ce que l'appelant dit attendre. Il ignore tout du
 * métier et ne persiste rien — l'onboarding, les demandes de modification (RIB, enfant) et les
 * justificatifs de congé décrivent chacun leurs attentes et rangent le verdict où bon leur
 * semble.</p>
 */
public interface DocumentVerificationService {

    /** Vrai lorsque l'endpoint et la clé Azure sont provisionnés. */
    boolean isEnabled();

    /**
     * Analyse le document puis confronte les informations extraites aux attentes fournies.
     * Les attentes sans valeur sont ignorées : on ne signale jamais un écart sur une donnée
     * que le SIRH ne connaît pas.
     *
     * @param file         document stocké (MinIO) à analyser
     * @param model        modèle Azure : identité structurée ou OCR texte
     * @param expectations informations attendues sur le document
     * @throws com.example.sirh.shared.exception.ServiceUnavailableException si l'OCR est
     *         indisponible, non configuré, ou si le document est illisible
     */
    DocumentVerificationResult verify(StoredFile file, OcrModel model, List<ExpectedField> expectations);

    /**
     * Variante qui ne lève jamais : tout échec est converti en résultat {@code ERROR} porteur du
     * message. Destinée aux analyses déclenchées automatiquement (dépôt d'un justificatif,
     * soumission d'une demande), qui ne doivent jamais faire échouer l'action de l'utilisateur.
     */
    DocumentVerificationResult verifyQuietly(StoredFile file, OcrModel model, List<ExpectedField> expectations);
}
