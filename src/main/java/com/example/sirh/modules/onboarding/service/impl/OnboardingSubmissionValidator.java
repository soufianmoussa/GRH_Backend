package com.example.sirh.modules.onboarding.service.impl;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.entity.Conjoint;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.agent.repository.ConjointRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.enums.OnboardingDocumentStatus;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Source de vérité de la complétude d'un dossier d'onboarding au moment de la SOUMISSION.
 *
 * <p>Réplique côté serveur les règles que le frontend applique dans son récapitulatif
 * ({@code recapIssues}) afin que l'API ne puisse pas être contournée :
 * photo, scan CIN, attestation RIB et au moins un diplôme avec scan sont toujours requis ;
 * un agent marié doit fournir les informations du conjoint et l'acte de mariage ;
 * chaque enfant déclaré doit avoir un acte de naissance.</p>
 *
 * <p>Une fois la complétude vérifiée, {@link #syncOnboardingDocuments} reflète les fichiers
 * stockés en {@code AgentDocument} dans des lignes {@code OnboardingDocument} pour que l'écran
 * de revue admin ({@code validateOnboarding}) porte sur les vrais fichiers (et non sur le seul CIN).</p>
 */
@Component
@RequiredArgsConstructor
public class OnboardingSubmissionValidator {

    private final AgentDocumentRepository agentDocumentRepository;
    private final StoredFileRepository storedFileRepository;
    private final DiplomeRepository diplomeRepository;
    private final ConjointRepository conjointRepository;
    private final EnfantRepository enfantRepository;
    private final OnboardingDocumentRepository onboardingDocumentRepository;

    /** Types toujours obligatoires, quel que soit l'agent. */
    private static final List<AgentDocumentType> ALWAYS_REQUIRED = List.of(
            AgentDocumentType.PHOTO_PROFIL,
            AgentDocumentType.CARTE_NATIONALE,
            AgentDocumentType.ATTESTATION_RIB
    );

    /** Lève une {@link BadRequestException} listant les éléments manquants si le dossier est incomplet. */
    public void validate(OnboardingProcess process) {
        List<String> missing = collectMissing(process);
        if (!missing.isEmpty()) {
            throw new BadRequestException(
                    "Dossier incomplet, éléments obligatoires manquants : " + String.join(" ; ", missing) + ".");
        }
    }

    /** Liste lisible des éléments obligatoires manquants (vide = dossier complet). */
    public List<String> collectMissing(OnboardingProcess process) {
        Agent agent = process.getAgent();
        Long agentId = agent.getId();
        List<String> missing = new ArrayList<>();

        if (!hasFile(agentId, AgentDocumentType.PHOTO_PROFIL)) {
            missing.add("Photo de profil");
        }
        if (!hasFile(agentId, AgentDocumentType.CARTE_NATIONALE)) {
            missing.add("Scan de la CIN");
        }
        if (!hasFile(agentId, AgentDocumentType.ATTESTATION_RIB)) {
            missing.add("Attestation RIB");
        }

        List<DiplomeEntity> diplomes = diplomeRepository
                .findByAgent_MatriculeOrderByDateObtentionDesc(agent.getMatricule());
        if (diplomes.isEmpty()) {
            missing.add("Au moins un diplôme");
        } else if (diplomes.stream().noneMatch(d -> storedFileRepository.findByDiplomeId(d.getId()).isPresent())) {
            missing.add("Au moins un diplôme avec scan");
        }

        if (agent.getSituation() == SituationFamiliale.M) {
            Conjoint conjoint = conjointRepository.findByAgent_Id(agentId).orElse(null);
            if (conjoint == null
                    || isBlank(conjoint.getNom())
                    || isBlank(conjoint.getPrenom())
                    || isBlank(conjoint.getCin())) {
                missing.add("Informations du conjoint (nom, prénom et CIN)");
            }
            if (!hasFile(agentId, AgentDocumentType.ACTE_MARIAGE)) {
                missing.add("Acte de mariage");
            }
        }

        long enfants = enfantRepository.findAllByAgent_IdOrderByDateNaissanceAsc(agentId).size();
        if (enfants > 0) {
            long actes = countFiles(agentId, AgentDocumentType.ACTE_NAISSANCE);
            if (actes < enfants) {
                missing.add("Acte de naissance manquant pour " + (enfants - actes) + " enfant(s)");
            }
        }

        return missing;
    }

    /**
     * Projette les pièces réellement téléversées par l'agent ({@code AgentDocument} + {@link StoredFile})
     * dans des lignes {@link OnboardingDocument}, seule et unique surface de revue de l'administrateur.
     *
     * <p><b>Idempotent et dé-dupliquant.</b> Chaque ligne est identifiée par sa pièce source
     * ({@code agentDocument}), pas par son fichier : ré-téléverser un acte de naissance ou re-soumettre
     * un dossier rejeté met à jour la ligne existante au lieu d'en créer une seconde. Les lignes
     * devenues orphelines (pièce supprimée par l'agent) sont retirées, et le statut de revue n'est
     * remis à {@code PENDING_REVIEW} que si le fichier a effectivement changé — un document déjà
     * validé ne redevient pas « en revue » à chaque rafraîchissement de l'écran admin.</p>
     */
    public void syncOnboardingDocuments(OnboardingProcess process, User actor) {
        Long agentId = process.getAgent().getId();
        List<OnboardingDocument> rows = new ArrayList<>(
                onboardingDocumentRepository.findByProcess_IdOrderByIdAsc(process.getId()));
        Set<Long> keptRowIds = new HashSet<>();

        for (AgentDocumentEntity source : reviewableDocuments(process)) {
            StoredFile file = storedFileRepository.findByAgentDocumentId(source.getId()).orElse(null);
            if (file == null) {
                continue; // pièce déclarée mais sans fichier : rien à faire relire à l'admin
            }
            OnboardingDocument row = matchRow(rows, source);
            if (row == null) {
                row = OnboardingDocument.builder()
                        .process(process)
                        .agent(process.getAgent())
                        .documentType(source.getDocumentType())
                        .build();
                rows.add(row);
            }
            row.setAgentDocument(source);
            row.setDocumentType(source.getDocumentType());
            row.setTitle(rowTitle(source));
            row.setRequired(true);
            applyFile(row, file, actor);
            keptRowIds.add(onboardingDocumentRepository.save(row).getId());
        }

        // Lignes qui ne correspondent plus à aucune pièce : doublons hérités ou pièce supprimée.
        // On garde uniquement le marqueur CIN semé à l'initialisation tant qu'aucun scan n'existe.
        for (OnboardingDocument row : rows) {
            if (row.getId() == null || keptRowIds.contains(row.getId())) {
                continue;
            }
            if (row.getAgentDocument() == null && row.getStoredFile() == null
                    && row.getDocumentType() == AgentDocumentType.CARTE_NATIONALE) {
                continue;
            }
            onboardingDocumentRepository.delete(row);
        }
    }

    /** Pièces agent que l'administrateur doit relire, dans un ordre d'affichage stable. */
    private List<AgentDocumentEntity> reviewableDocuments(OnboardingProcess process) {
        List<AgentDocumentType> expected = new ArrayList<>(List.of(
                AgentDocumentType.CARTE_NATIONALE,
                AgentDocumentType.PHOTO_PROFIL,
                AgentDocumentType.ATTESTATION_RIB));
        if (process.getAgent().getSituation() == SituationFamiliale.M) {
            expected.add(AgentDocumentType.ACTE_MARIAGE);
        }
        expected.add(AgentDocumentType.ACTE_NAISSANCE);

        List<AgentDocumentEntity> all = agentDocumentRepository
                .findByAgent_IdOrderByCreatedAtDesc(process.getAgent().getId());
        List<AgentDocumentEntity> ordered = new ArrayList<>();
        for (AgentDocumentType type : expected) {
            all.stream().filter(d -> d.getDocumentType() == type).forEach(ordered::add);
        }
        return ordered;
    }

    /**
     * Retrouve la ligne de revue d'une pièce : par lien direct, sinon en adoptant une ancienne ligne
     * de même type non encore rattachée (ligne CIN semée, lignes pontées avant l'ajout du lien).
     */
    private OnboardingDocument matchRow(List<OnboardingDocument> rows, AgentDocumentEntity source) {
        return rows.stream()
                .filter(r -> r.getAgentDocument() != null && r.getAgentDocument().getId().equals(source.getId()))
                .findFirst()
                .orElseGet(() -> rows.stream()
                        .filter(r -> r.getAgentDocument() == null && r.getDocumentType() == source.getDocumentType())
                        .findFirst()
                        .orElse(null));
    }

    /** Libellé lisible : titre saisi par l'agent s'il est parlant, sinon libellé métier du type. */
    private String rowTitle(AgentDocumentEntity source) {
        String title = source.getTitle();
        if (title != null && !title.isBlank() && !title.equalsIgnoreCase(source.getDocumentType().name())) {
            return title.length() > 150 ? title.substring(0, 150) : title;
        }
        return DEFAULT_TITLES.getOrDefault(source.getDocumentType(), source.getDocumentType().name());
    }

    private static final Map<AgentDocumentType, String> DEFAULT_TITLES = Map.of(
            AgentDocumentType.CARTE_NATIONALE, "Carte nationale d'identité",
            AgentDocumentType.PHOTO_PROFIL, "Photo de profil",
            AgentDocumentType.ATTESTATION_RIB, "Attestation RIB",
            AgentDocumentType.ACTE_MARIAGE, "Acte de mariage",
            AgentDocumentType.ACTE_NAISSANCE, "Acte de naissance"
    );

    // ----- helpers -----

    private boolean hasFile(Long agentId, AgentDocumentType type) {
        return agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(d -> d.getDocumentType() == type)
                .anyMatch(d -> storedFileRepository.findByAgentDocumentId(d.getId()).isPresent());
    }

    private long countFiles(Long agentId, AgentDocumentType type) {
        return agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(d -> d.getDocumentType() == type)
                .filter(d -> storedFileRepository.findByAgentDocumentId(d.getId()).isPresent())
                .count();
    }

    /**
     * Rattache le fichier courant. Un fichier inchangé laisse la décision de revue et le résultat
     * OCR intacts ; un fichier remplacé invalide les deux (le document doit être relu).
     */
    private void applyFile(OnboardingDocument row, StoredFile file, User actor) {
        StoredFile current = row.getStoredFile();
        if (current != null && current.getId().equals(file.getId())) {
            return;
        }
        row.setStoredFile(file);
        if (actor != null) { // null lors d'une synchronisation de lecture : on garde l'auteur connu
            row.setUploadedBy(actor);
        }
        row.setUploadedAt(file.getUploadedAt() != null ? file.getUploadedAt() : LocalDateTime.now());
        row.setStatus(OnboardingDocumentStatus.PENDING_REVIEW);
        row.setReviewedBy(null);
        row.setReviewedAt(null);
        row.setRejectionReason(null);
        row.setExtractedDataJson(null);
        row.setConfidenceScore(null);
        row.setVerificationStatus(null);
        row.setVerificationErrorsJson(null);
        row.setAnalyzedAt(null);
        row.setManualOverride(false);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
