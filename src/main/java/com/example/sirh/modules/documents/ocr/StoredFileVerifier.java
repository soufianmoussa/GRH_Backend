package com.example.sirh.modules.documents.ocr;

import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lance une vérification et range le verdict sur le fichier lui-même.
 *
 * <p>Trait d'union entre le moteur ({@link DocumentVerificationService}, sans état) et les
 * modules dont le document EST un {@link StoredFile} : demandes de modification (RIB, enfant)
 * et justificatifs de congé. Évite de dupliquer la même dizaine de lignes de persistance et de
 * (dé)sérialisation dans chacun d'eux.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoredFileVerifier {

    private final DocumentVerificationService verificationService;
    private final StoredFileRepository storedFileRepository;
    private final ObjectMapper objectMapper;

    public boolean isEnabled() {
        return verificationService.isEnabled();
    }

    /**
     * Analyse le fichier puis enregistre le verdict dessus. Ne lève jamais : ces vérifications
     * sont déclenchées au dépôt d'un document et ne doivent en aucun cas faire échouer
     * l'enregistrement de la demande de l'agent — un échec est simplement consigné en
     * {@code ERROR}, et l'administrateur peut relancer l'analyse depuis son écran.
     */
    public StoredFile verifyAndStore(StoredFile file, OcrModel model, List<ExpectedField> expectations) {
        if (file == null) {
            return null;
        }
        if (!isEnabled()) {
            // OCR non configuré : on laisse le verdict vide plutôt que d'afficher une fausse erreur.
            return file;
        }
        DocumentVerificationResult result = verificationService.verifyQuietly(file, model, expectations);

        file.setVerificationStatus(result.status().name());
        file.setVerificationConfidence(result.confidence());
        file.setVerificationMessage(truncate(result.message()));
        file.setVerificationDetailsJson(result.checks().isEmpty() ? null : writeJson(result.checks()));
        file.setVerifiedAt(LocalDateTime.now());
        return storedFileRepository.save(file);
    }

    /** Relit le détail persisté (liste vide si le fichier n'a jamais été analysé). */
    public List<DocumentFieldCheck> readChecks(StoredFile file) {
        String json = file == null ? null : file.getVerificationDetailsJson();
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<DocumentFieldCheck>>() {});
        } catch (Exception ex) {
            log.warn("Détail de vérification illisible pour le fichier id={}", file.getId());
            return List.of();
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            log.warn("Sérialisation du résultat OCR impossible", ex);
            return null;
        }
    }

    /** La colonne message est bornée à 500 caractères. */
    private String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 500 ? message.substring(0, 497) + "..." : message;
    }
}
