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
import java.util.List;
import java.util.Optional;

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
     * Crée/met à jour des lignes {@link OnboardingDocument} requises pointant vers les {@link StoredFile}
     * des {@code AgentDocument} (photo, RIB, acte de mariage si marié, actes de naissance), pour que la
     * validation admin opère sur les vrais fichiers. Idempotent : un même fichier n'est jamais ponté deux fois.
     */
    public void syncOnboardingDocuments(OnboardingProcess process, User actor) {
        Long agentId = process.getAgent().getId();
        List<OnboardingDocument> existingRows = onboardingDocumentRepository
                .findByProcess_IdOrderByIdAsc(process.getId());

        bridgeSingle(process, agentId, AgentDocumentType.PHOTO_PROFIL, "Photo de profil", actor, existingRows);
        bridgeSingle(process, agentId, AgentDocumentType.ATTESTATION_RIB, "Attestation RIB", actor, existingRows);
        if (process.getAgent().getSituation() == SituationFamiliale.M) {
            bridgeSingle(process, agentId, AgentDocumentType.ACTE_MARIAGE, "Acte de mariage", actor, existingRows);
        }
        bridgeMultiple(process, agentId, AgentDocumentType.ACTE_NAISSANCE, "Acte de naissance", actor, existingRows);
    }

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

    /** Ponte le fichier le plus récent du type donné vers une unique ligne OnboardingDocument. */
    private void bridgeSingle(OnboardingProcess process, Long agentId, AgentDocumentType type,
                              String title, User actor, List<OnboardingDocument> existingRows) {
        Optional<StoredFile> file = agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(d -> d.getDocumentType() == type)
                .map(AgentDocumentEntity::getId)
                .map(storedFileRepository::findByAgentDocumentId)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst();
        if (file.isEmpty()) {
            return;
        }
        StoredFile sf = file.get();
        OnboardingDocument row = existingRows.stream()
                .filter(r -> r.getDocumentType() == type)
                .findFirst()
                .orElse(null);
        if (row == null) {
            existingRows.add(saveBridgedRow(process, type, title, sf, actor));
        } else if (row.getStoredFile() == null || !row.getStoredFile().getId().equals(sf.getId())) {
            applyBridgedFile(row, sf, actor);
        }
    }

    /** Ponte chaque fichier du type donné (un par enfant) vers une ligne OnboardingDocument distincte. */
    private void bridgeMultiple(OnboardingProcess process, Long agentId, AgentDocumentType type,
                                String title, User actor, List<OnboardingDocument> existingRows) {
        List<AgentDocumentEntity> docs = agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(agentId).stream()
                .filter(d -> d.getDocumentType() == type)
                .toList();
        int index = 1;
        for (AgentDocumentEntity ad : docs) {
            StoredFile sf = storedFileRepository.findByAgentDocumentId(ad.getId()).orElse(null);
            if (sf == null) {
                continue;
            }
            boolean alreadyBridged = existingRows.stream()
                    .anyMatch(r -> r.getStoredFile() != null && r.getStoredFile().getId().equals(sf.getId()));
            if (alreadyBridged) {
                index++;
                continue;
            }
            existingRows.add(saveBridgedRow(process, type, title + " #" + index, sf, actor));
            index++;
        }
    }

    private OnboardingDocument saveBridgedRow(OnboardingProcess process, AgentDocumentType type,
                                              String title, StoredFile sf, User actor) {
        OnboardingDocument row = OnboardingDocument.builder()
                .process(process)
                .agent(process.getAgent())
                .documentType(type)
                .title(title)
                .required(true)
                .status(OnboardingDocumentStatus.PENDING_REVIEW)
                .build();
        applyBridgedFile(row, sf, actor);
        return onboardingDocumentRepository.save(row);
    }

    private void applyBridgedFile(OnboardingDocument row, StoredFile sf, User actor) {
        row.setStoredFile(sf);
        row.setUploadedBy(actor);
        row.setUploadedAt(LocalDateTime.now());
        row.setStatus(OnboardingDocumentStatus.PENDING_REVIEW);
        row.setRejectionReason(null);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
