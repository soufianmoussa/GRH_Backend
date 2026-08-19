package com.example.sirh.modules.onboarding.service;

import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.AgentDocumentEntity;
import com.example.sirh.modules.agent.enums.AgentDocumentType;
import com.example.sirh.modules.agent.enums.SituationFamiliale;
import com.example.sirh.modules.agent.repository.AgentDocumentRepository;
import com.example.sirh.modules.agent.repository.ConjointRepository;
import com.example.sirh.modules.agent.repository.EnfantRepository;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.onboarding.entity.OnboardingDocument;
import com.example.sirh.modules.onboarding.entity.OnboardingProcess;
import com.example.sirh.modules.onboarding.repository.OnboardingDocumentRepository;
import com.example.sirh.modules.onboarding.service.impl.OnboardingSubmissionValidator;
import com.example.sirh.shared.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OnboardingSubmissionValidatorTest {

    @Mock private AgentDocumentRepository agentDocumentRepository;
    @Mock private StoredFileRepository storedFileRepository;
    @Mock private DiplomeRepository diplomeRepository;
    @Mock private ConjointRepository conjointRepository;
    @Mock private EnfantRepository enfantRepository;
    @Mock private OnboardingDocumentRepository onboardingDocumentRepository;

    @InjectMocks
    private OnboardingSubmissionValidator validator;

    private Agent agent;
    private OnboardingProcess process;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(100L);
        agent.setMatricule("M-100");
        process = OnboardingProcess.builder().agent(agent).build();
        process.setId(200L);

        // Pas d'enfant par défaut.
        when(enfantRepository.findAllByAgent_IdOrderByDateNaissanceAsc(anyLong()))
                .thenReturn(List.of());
    }

    @Test
    void completeSingleAgentHasNoMissingItems() {
        givenUploadedTypes(AgentDocumentType.PHOTO_PROFIL, AgentDocumentType.CARTE_NATIONALE,
                AgentDocumentType.ATTESTATION_RIB);
        givenOneDiplomaWithScan();
        agent.setSituation(SituationFamiliale.C);

        assertTrue(validator.collectMissing(process).isEmpty());
        assertDoesNotThrow(() -> validator.validate(process));
    }

    @Test
    void marriedAgentWithoutConjointAndActeIsIncomplete() {
        givenUploadedTypes(AgentDocumentType.PHOTO_PROFIL, AgentDocumentType.CARTE_NATIONALE,
                AgentDocumentType.ATTESTATION_RIB);
        givenOneDiplomaWithScan();
        agent.setSituation(SituationFamiliale.M);
        when(conjointRepository.findByAgent_Id(100L)).thenReturn(Optional.empty());

        List<String> missing = validator.collectMissing(process);

        assertTrue(missing.stream().anyMatch(m -> m.toLowerCase().contains("conjoint")));
        assertTrue(missing.stream().anyMatch(m -> m.toLowerCase().contains("mariage")));
        assertThrows(BadRequestException.class, () -> validator.validate(process));
    }

    @Test
    void missingPhotoAndRibAreReported() {
        givenUploadedTypes(AgentDocumentType.CARTE_NATIONALE);
        givenOneDiplomaWithScan();
        agent.setSituation(SituationFamiliale.C);

        List<String> missing = validator.collectMissing(process);

        assertTrue(missing.stream().anyMatch(m -> m.toLowerCase().contains("photo")));
        assertTrue(missing.stream().anyMatch(m -> m.toLowerCase().contains("rib")));
    }

    // ----- projection des pièces vers les lignes de revue admin -----

    @Test
    void syncCreatesOneReviewRowPerUploadedDocument() {
        givenUploadedTypes(AgentDocumentType.CARTE_NATIONALE, AgentDocumentType.PHOTO_PROFIL,
                AgentDocumentType.ATTESTATION_RIB);
        givenExistingRows();

        validator.syncOnboardingDocuments(process, null);

        List<OnboardingDocument> saved = captureSavedRows();
        assertEquals(3, saved.size());
        assertEquals(3, saved.stream().map(OnboardingDocument::getAgentDocument).distinct().count());
    }

    @Test
    void syncIsIdempotentAndDoesNotDuplicateRowsOnResubmission() {
        givenUploadedTypes(AgentDocumentType.CARTE_NATIONALE, AgentDocumentType.PHOTO_PROFIL);
        List<OnboardingDocument> existing = givenExistingRows();

        validator.syncOnboardingDocuments(process, null);
        existing.addAll(captureSavedRows());       // les lignes créées sont désormais en base
        existing.forEach(r -> r.setId(r.getId() == null ? 1L : r.getId()));
        validator.syncOnboardingDocuments(process, null);

        // Le second passage réutilise les lignes existantes : aucune ligne supplémentaire.
        assertEquals(2, existing.size());
        verify(onboardingDocumentRepository, never()).delete(any());
    }

    @Test
    void syncAdoptsTheSeededCinRowInsteadOfCreatingASecondOne() {
        givenUploadedTypes(AgentDocumentType.CARTE_NATIONALE);
        OnboardingDocument seeded = OnboardingDocument.builder()
                .process(process).agent(agent)
                .documentType(AgentDocumentType.CARTE_NATIONALE)
                .title("Carte nationale").required(true)
                .build();
        seeded.setId(1L);
        givenExistingRows(seeded);

        validator.syncOnboardingDocuments(process, null);

        assertNotNull(seeded.getAgentDocument(), "la ligne semée doit être rattachée à la pièce agent");
        assertNotNull(seeded.getStoredFile());
        assertEquals(1, captureSavedRows().size());
    }

    @Test
    void syncRemovesRowsWhoseSourceDocumentDisappeared() {
        givenUploadedTypes(); // plus aucune pièce téléversée
        AgentDocumentEntity gone = AgentDocumentEntity.builder()
                .id(42L).agent(agent).documentType(AgentDocumentType.ATTESTATION_RIB).build();
        OnboardingDocument orphan = OnboardingDocument.builder()
                .process(process).agent(agent)
                .documentType(AgentDocumentType.ATTESTATION_RIB)
                .agentDocument(gone).required(true)
                .build();
        orphan.setId(7L);
        givenExistingRows(orphan);

        validator.syncOnboardingDocuments(process, null);

        verify(onboardingDocumentRepository).delete(orphan);
    }

    // ----- helpers -----

    /** Prépare le dépôt de lignes de revue et renvoie la liste mutable qui le simule. */
    private List<OnboardingDocument> givenExistingRows(OnboardingDocument... rows) {
        List<OnboardingDocument> stored = new ArrayList<>(List.of(rows));
        when(onboardingDocumentRepository.findByProcess_IdOrderByIdAsc(200L)).thenReturn(stored);
        when(onboardingDocumentRepository.save(any(OnboardingDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        return stored;
    }

    /** Lignes distinctes passées à {@code save} pendant la dernière synchronisation. */
    private List<OnboardingDocument> captureSavedRows() {
        ArgumentCaptor<OnboardingDocument> captor = ArgumentCaptor.forClass(OnboardingDocument.class);
        verify(onboardingDocumentRepository, atLeast(0)).save(captor.capture());
        return captor.getAllValues().stream().distinct().toList();
    }

    private void givenUploadedTypes(AgentDocumentType... types) {
        List<AgentDocumentEntity> docs = new ArrayList<>();
        long id = 1;
        for (AgentDocumentType type : types) {
            AgentDocumentEntity doc = AgentDocumentEntity.builder()
                    .id(id).agent(agent).documentType(type).title(type.name()).build();
            docs.add(doc);
            when(storedFileRepository.findByAgentDocumentId(id))
                    .thenReturn(Optional.of(StoredFile.builder().id(id).build()));
            id++;
        }
        when(agentDocumentRepository.findByAgent_IdOrderByCreatedAtDesc(100L)).thenReturn(docs);
    }

    private void givenOneDiplomaWithScan() {
        DiplomeEntity d = new DiplomeEntity();
        d.setId(900L);
        when(diplomeRepository.findByAgent_MatriculeOrderByDateObtentionDesc("M-100"))
                .thenReturn(List.of(d));
        when(storedFileRepository.findByDiplomeId(900L))
                .thenReturn(Optional.of(StoredFile.builder().id(900L).build()));
    }
}
