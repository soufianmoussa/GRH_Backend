package com.example.sirh.modules.documents.ocr;

import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.service.MinioStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DocumentVerificationServiceImplTest {

    @Mock private AzureDocumentIntelligenceClient client;
    @Mock private MinioStorageService minioStorageService;

    @InjectMocks
    private DocumentVerificationServiceImpl service;

    private StoredFile file;

    @BeforeEach
    void setUp() {
        file = StoredFile.builder()
                .id(1L).bucketName("b").objectName("o").contentType("application/pdf").build();
        when(minioStorageService.downloadFile(any(), any())).thenReturn(new byte[]{1, 2, 3});
        when(client.properties()).thenReturn(new AzureDocumentIntelligenceProperties(
                "https://x", "key", null, null, null, null, null, null));
    }

    /** Le contenu textuel que l'OCR est censé avoir lu sur le document. */
    private void givenDocumentText(String text) {
        when(client.analyze(any(), any(), any()))
                .thenReturn(new AnalyzedDocument("prebuilt-read", text, Map.of(), Map.of(), 0.9));
    }

    private void givenStructuredFields(Map<String, String> fields) {
        when(client.analyze(any(), any(), any()))
                .thenReturn(new AnalyzedDocument("prebuilt-idDocument", "", fields, Map.of(), 0.95));
    }

    @Test
    void concordanceQuandToutesLesValeursSontPresentes() {
        givenDocumentText("Attestation RIB\nTitulaire : MOUSSA Soufiane\nRIB 007810000123456789012345");

        var result = service.verify(file, OcrModel.READ, List.of(
                ExpectedField.text("nom", "Nom", "Moussa"),
                ExpectedField.text("rib", "RIB", "007810000123456789012345")));

        assertEquals(DocumentVerificationStatus.MATCH, result.status());
        assertTrue(result.checks().stream()
                .allMatch(c -> c.getStatus() == DocumentVerificationStatus.MATCH));
    }

    @Test
    void accentsEtSeparateursNEmpechentPasLaConcordance() {
        givenDocumentText("Nom : BENALI  |  RIB : 007 810 0001 2345 6789 012345");

        var result = service.verify(file, OcrModel.READ, List.of(
                ExpectedField.text("nom", "Nom", "Bénali"),
                ExpectedField.text("rib", "RIB", "007810000123456789012345")));

        assertEquals(DocumentVerificationStatus.MATCH, result.status());
    }

    @Test
    void informationAbsenteEstMissingEtNonMismatch() {
        givenDocumentText("Attestation bancaire sans numero lisible");

        var result = service.verify(file, OcrModel.READ,
                List.of(ExpectedField.text("rib", "RIB", "007810000123456789012345")));

        assertEquals(DocumentVerificationStatus.MISSING, result.status());
        assertNull(result.checks().get(0).getExtracted());
    }

    @Test
    void champStructureDivergentEstUnMismatch() {
        givenStructuredFields(Map.of("LastName", "AUTRE", "DocumentNumber", "AB12345"));

        var result = service.verify(file, OcrModel.ID_DOCUMENT, List.of(
                ExpectedField.structured("nom", "Nom", "Moussa", "LastName")));

        assertEquals(DocumentVerificationStatus.MISMATCH, result.status());
        assertEquals("AUTRE", result.checks().get(0).getExtracted());
    }

    @Test
    void attenteSansValeurEstIgnoree() {
        givenDocumentText("Document quelconque");

        var result = service.verify(file, OcrModel.READ, List.of(
                ExpectedField.text("rib", "RIB", null),
                ExpectedField.text("iban", "IBAN", "   ")));

        // Rien à confronter : on ne signale surtout pas un écart sur une donnée inconnue du SIRH.
        assertEquals(DocumentVerificationStatus.UNSUPPORTED, result.status());
        assertTrue(result.checks().isEmpty());
    }

    // ----- dates : le coeur de la verification des justificatifs de conge -----

    @Test
    void dateReconnueQuelQueSoitLeFormat() {
        givenDocumentText("Arret de travail du 12/01/2026 au 2026-01-20, etabli le 11 janvier 2026.");

        var result = service.verify(file, OcrModel.READ, List.of(
                ExpectedField.date("debut", "Debut", LocalDate.of(2026, 1, 12)),
                ExpectedField.date("fin", "Fin", LocalDate.of(2026, 1, 20)),
                ExpectedField.date("emission", "Emission", LocalDate.of(2026, 1, 11))));

        assertEquals(DocumentVerificationStatus.MATCH, result.status());
    }

    @Test
    void periodeDifferenteEstUnMismatchQuiListeLesDatesLues() {
        givenDocumentText("Certificat medical du 01/03/2026 au 05/03/2026");

        var result = service.verify(file, OcrModel.READ,
                List.of(ExpectedField.date("debut", "Debut", LocalDate.of(2026, 1, 12))));

        var check = result.checks().get(0);
        assertEquals(DocumentVerificationStatus.MISMATCH, check.getStatus());
        assertNotNull(check.getExtracted(), "les dates lues doivent etre montrees a l'administrateur");
        assertTrue(check.getExtracted().contains("2026-03-01"));
    }

    @Test
    void documentSansAucuneDateEstMissing() {
        givenDocumentText("Certificat medical illisible");

        var result = service.verify(file, OcrModel.READ,
                List.of(ExpectedField.date("debut", "Debut", LocalDate.of(2026, 1, 12))));

        assertEquals(DocumentVerificationStatus.MISSING, result.status());
    }

    @Test
    void verdictGlobalRetientLeCasLePlusSevere() {
        givenDocumentText("Nom : MOUSSA. Aucune date.");

        var result = service.verify(file, OcrModel.READ, List.of(
                ExpectedField.text("nom", "Nom", "Moussa"),               // MATCH
                ExpectedField.date("debut", "Debut", LocalDate.of(2026, 1, 12)))); // MISSING

        assertEquals(DocumentVerificationStatus.MISSING, result.status());
    }

    @Test
    void verifyQuietlyNeLevePasEtRenvoieUneErreur() {
        when(client.analyze(any(), any(), any()))
                .thenThrow(new com.example.sirh.shared.exception.ServiceUnavailableException("Azure HS"));

        var result = service.verifyQuietly(file, OcrModel.READ,
                List.of(ExpectedField.text("nom", "Nom", "Moussa")));

        assertEquals(DocumentVerificationStatus.ERROR, result.status());
        assertEquals("Azure HS", result.message());
    }
}
