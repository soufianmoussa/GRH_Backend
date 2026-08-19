package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.Conjoint;
import com.example.sirh.modules.agent.entity.CoordonneesBancaires;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.agent.repository.ConjointRepository;
import com.example.sirh.modules.agent.repository.CoordonneesBancairesRepository;
import com.example.sirh.modules.documents.ocr.DocumentFieldCheck;
import com.example.sirh.modules.documents.ocr.DocumentVerificationResult;
import com.example.sirh.modules.documents.ocr.DocumentVerificationService;
import com.example.sirh.modules.documents.ocr.DocumentVerificationStatus;
import com.example.sirh.modules.documents.ocr.ExpectedField;
import com.example.sirh.modules.documents.ocr.OcrModel;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.service.OnboardingDocumentOcrService;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ServiceUnavailableException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Vérification OCR des pièces d'onboarding.
 *
 * <p>Ce service ne fait que <b>décrire les attentes</b> propres au dossier d'intégration —
 * identité sur la CIN, coordonnées bancaires sur l'attestation RIB, identité des époux sur
 * l'acte de mariage — puis ranger le verdict sur la ligne de revue. L'extraction et la
 * comparaison sont assurées par {@link DocumentVerificationService}, partagé avec les demandes
 * de modification et les justificatifs de congé.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnboardingDocumentOcrServiceImpl implements OnboardingDocumentOcrService {

    private final DocumentVerificationService verificationService;
    private final OnboardingDocumentRepository documentRepository;
    private final ConjointRepository conjointRepository;
    private final CoordonneesBancairesRepository coordonneesBancairesRepository;
    private final ObjectMapper objectMapper;

    /** Types sans information textuelle à confronter : la photo de profil n'est jamais « vérifiée ». */
    private static final List<AgentDocumentType> NON_VERIFIABLE = List.of(AgentDocumentType.PHOTO_PROFIL);

    @Override
    public boolean isEnabled() {
        return verificationService.isEnabled();
    }

    @Override
    public boolean isAnalyzeOnSubmitEnabled() {
        return analyzeOnSubmit;
    }

    /** Injecté via la configuration Azure ; voir {@code azure.document-intelligence.analyze-on-submit}. */
    @org.springframework.beans.factory.annotation.Value("${azure.document-intelligence.analyze-on-submit:false}")
    private boolean analyzeOnSubmit;

    @Override
    public boolean isVerifiable(OnboardingDocument document) {
        return document != null
                && document.getStoredFile() != null
                && !NON_VERIFIABLE.contains(document.getDocumentType());
    }

    @Override
    @Transactional
    public void analyze(OnboardingDocument document) {
        if (document.getStoredFile() == null) {
            throw new BadRequestException("Le document ne contient aucun fichier à analyser");
        }
        if (!isVerifiable(document)) {
            persistUnsupported(document);
            return;
        }
        if (!isEnabled()) {
            throw new ServiceUnavailableException(
                    "La vérification OCR n'est pas configurée (endpoint ou clé Azure manquants). "
                            + "Contactez l'administrateur.");
        }

        OcrModel model = document.getDocumentType() == AgentDocumentType.CARTE_NATIONALE
                ? OcrModel.ID_DOCUMENT
                : OcrModel.READ;

        DocumentVerificationResult result =
                verificationService.verify(document.getStoredFile(), model, expectationsFor(document));
        persist(document, result);
    }

    @Override
    @Transactional
    public int analyzeAll(Long processId) {
        int analyzed = 0;
        for (OnboardingDocument document : documentRepository.findByProcess_IdOrderByIdAsc(processId)) {
            if (document.getStoredFile() == null) {
                continue;
            }
            if (!isVerifiable(document)) {
                persistUnsupported(document);
                continue;
            }
            try {
                analyze(document);
                analyzed++;
            } catch (RuntimeException ex) {
                // Un document illisible ne doit jamais bloquer la revue des autres.
                log.warn("Analyse OCR impossible pour le document onboarding id={} : {}",
                        document.getId(), ex.getMessage());
                persist(document, DocumentVerificationResult.error(ex.getMessage()));
            }
        }
        return analyzed;
    }

    @Override
    public List<DocumentFieldCheck> readChecks(OnboardingDocument document) {
        String json = document.getVerificationErrorsJson();
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<DocumentFieldCheck>>() {});
        } catch (Exception ex) {
            log.warn("Détail de vérification illisible pour le document id={}", document.getId());
            return List.of();
        }
    }

    // ----- attentes propres au dossier d'onboarding -----

    /**
     * Informations que l'on s'attend à retrouver sur la pièce, tirées de la fiche de l'agent.
     * Un champ non renseigné dans le SIRH est simplement ignoré par le moteur de comparaison.
     */
    private List<ExpectedField> expectationsFor(OnboardingDocument document) {
        Agent agent = document.getAgent();
        List<ExpectedField> expectations = new ArrayList<>();

        switch (document.getDocumentType()) {
            case CARTE_NATIONALE -> {
                expectations.add(ExpectedField.structured("nom", "Nom", agent.getNom(), "LastName"));
                expectations.add(ExpectedField.structured("prenom", "Prénom", agent.getPrenom(), "FirstName"));
                expectations.add(ExpectedField.structured("cin", "Numéro CIN", agent.getCin(), "DocumentNumber"));
                expectations.add(ExpectedField.structured("dateNaissance", "Date de naissance",
                        agent.getDateNaissance() == null ? null : agent.getDateNaissance().toString(),
                        "DateOfBirth"));
            }
            case ATTESTATION_RIB -> {
                CoordonneesBancaires banque = coordonneesBancairesRepository
                        .findByAgent_Id(agent.getId()).orElse(null);
                expectations.add(ExpectedField.text("rib", "RIB", banque == null ? null : banque.getRib()));
                expectations.add(ExpectedField.text("iban", "IBAN", banque == null ? null : banque.getIban()));
                expectations.add(ExpectedField.text("nom", "Nom du titulaire", agent.getNom()));
                expectations.add(ExpectedField.text("prenom", "Prénom du titulaire", agent.getPrenom()));
            }
            case ACTE_MARIAGE -> {
                Conjoint conjoint = conjointRepository.findByAgent_Id(agent.getId()).orElse(null);
                expectations.add(ExpectedField.text("nom", "Nom de l'agent", agent.getNom()));
                expectations.add(ExpectedField.text("prenom", "Prénom de l'agent", agent.getPrenom()));
                expectations.add(ExpectedField.text("conjointNom", "Nom du conjoint",
                        conjoint == null ? null : conjoint.getNom()));
                expectations.add(ExpectedField.text("conjointPrenom", "Prénom du conjoint",
                        conjoint == null ? null : conjoint.getPrenom()));
            }
            case ACTE_NAISSANCE -> {
                expectations.add(ExpectedField.text("nom", "Nom de famille", agent.getNom()));
                expectations.add(ExpectedField.text("cin", "CIN du parent", agent.getCin()));
            }
            default -> {
                // Aucun jeu de règles : verdict UNSUPPORTED.
            }
        }
        return expectations;
    }

    // ----- persistance sur la ligne de revue -----

    private void persist(OnboardingDocument document, DocumentVerificationResult result) {
        document.setVerificationStatus(result.status().name());
        document.setConfidenceScore(result.confidence());
        document.setExtractedDataJson(writeJson(Map.of(
                "modelId", result.modelId() == null ? "" : result.modelId(),
                "fields", result.extracted(),
                "message", result.message() == null ? "" : result.message())));
        // La colonne historique `verification_errors_json` porte le détail COMPLET de la
        // confrontation (écarts inclus) : c'est lui qui alimente le tableau vu par l'admin.
        document.setVerificationErrorsJson(result.checks().isEmpty() ? null : writeJson(result.checks()));
        document.setAnalyzedAt(LocalDateTime.now());
        documentRepository.save(document);
    }

    private void persistUnsupported(OnboardingDocument document) {
        persist(document, new DocumentVerificationResult(
                DocumentVerificationStatus.UNSUPPORTED, List.of(), null,
                "Aucune information à confronter automatiquement pour ce type de document.",
                null, Map.of()));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            log.warn("Sérialisation du résultat OCR impossible", ex);
            return null;
        }
    }
}
