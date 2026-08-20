package com.example.sirh.modules.documents.ocr;

import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.service.MinioStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implémentation du moteur de vérification documentaire.
 *
 * <p>Deux stratégies de comparaison, choisies par attente :</p>
 * <ul>
 *   <li><b>Texte</b> — normalisation (majuscules, accents et séparateurs retirés) puis égalité
 *       souple : l'inclusion vaut égalité, car un OCR renvoie souvent « MOUSSA SOUFIANE » là où
 *       le SIRH n'enregistre que « SOUFIANE ».</li>
 *   <li><b>Date</b> — toutes les dates lisibles du document sont extraites puis comparées en
 *       {@link LocalDate}, ce qui rend la vérification indifférente au format (12/01/2026,
 *       2026-01-12, « 12 janvier 2026 »).</li>
 * </ul>
 *
 * <p>Distinction clé du verdict : {@code MISMATCH} signifie que le document affirme autre chose,
 * {@code MISSING} qu'il n'en parle pas. La première situation est un signal fort pour
 * l'administrateur, la seconde souvent bénigne (document partiel, scan de mauvaise qualité).</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentVerificationServiceImpl implements DocumentVerificationService {

    private final AzureDocumentIntelligenceClient client;
    private final MinioStorageService minioStorageService;

    @Override
    public boolean isEnabled() {
        return client.isConfigured();
    }

    @Override
    public DocumentVerificationResult verify(StoredFile file, OcrModel model,
                                             List<ExpectedField> expectations) {
        byte[] content = minioStorageService.downloadFile(file.getBucketName(), file.getObjectName());
        String modelId = model == OcrModel.ID_DOCUMENT
                ? client.properties().idModelId()
                : client.properties().readModelId();

        AnalyzedDocument analyzed = client.analyze(content, file.getContentType(), modelId);
        List<DocumentFieldCheck> checks = compare(analyzed, expectations);
        DocumentVerificationStatus status = overall(checks);

        return new DocumentVerificationResult(
                status, checks, confidenceOf(analyzed), summarize(status, checks),
                analyzed.modelId(), analyzed.fields());
    }

    @Override
    public DocumentVerificationResult verifyQuietly(StoredFile file, OcrModel model,
                                                    List<ExpectedField> expectations) {
        try {
            return verify(file, model, expectations);
        } catch (RuntimeException ex) {
            log.warn("Vérification OCR impossible pour le fichier id={} : {}", file.getId(), ex.getMessage());
            return DocumentVerificationResult.error(ex.getMessage());
        }
    }

    // ----- comparaison -----

    private List<DocumentFieldCheck> compare(AnalyzedDocument analyzed, List<ExpectedField> expectations) {
        Set<LocalDate> documentDates = null; // extrait paresseusement : inutile sans attente de date
        List<DocumentFieldCheck> checks = new ArrayList<>();

        for (ExpectedField expected : expectations) {
            if (expected == null || !expected.hasValue()) {
                continue; // rien d'enregistré côté SIRH : il n'y a rien à confronter
            }
            if (expected.kind() == ExpectedField.Kind.DATE) {
                if (documentDates == null) {
                    documentDates = extractDates(analyzed.content());
                }
                checks.add(checkDate(expected, documentDates));
            } else {
                checks.add(checkText(expected, analyzed));
            }
        }
        return checks;
    }

    /**
     * Le champ structuré Azure prime lorsqu'il existe ; sinon on cherche la valeur attendue dans
     * le texte intégral, d'où la distinction {@code MISMATCH} / {@code MISSING}.
     */
    private DocumentFieldCheck checkText(ExpectedField expected, AnalyzedDocument analyzed) {
        String extracted = expected.azureField() == null ? null : analyzed.field(expected.azureField());

        DocumentVerificationStatus status;
        if (!isBlank(extracted)) {
            status = matches(expected.value(), extracted)
                    ? DocumentVerificationStatus.MATCH
                    : DocumentVerificationStatus.MISMATCH;
        } else if (contains(analyzed.content(), expected.value())) {
            status = DocumentVerificationStatus.MATCH;
            extracted = expected.value();
        } else {
            status = DocumentVerificationStatus.MISSING;
        }
        return build(expected, extracted, status);
    }

    /**
     * Une date attendue est concordante si elle figure telle quelle parmi les dates du document.
     * Un document qui ne porte aucune date est {@code MISSING} ; un document daté qui ne mentionne
     * pas la date attendue est {@code MISMATCH} — on liste alors les dates réellement lues, ce qui
     * permet à l'administrateur de juger d'un coup d'œil.
     */
    private DocumentFieldCheck checkDate(ExpectedField expected, Set<LocalDate> documentDates) {
        LocalDate wanted = LocalDate.parse(expected.value());
        if (documentDates.contains(wanted)) {
            return build(expected, wanted.toString(), DocumentVerificationStatus.MATCH);
        }
        if (documentDates.isEmpty()) {
            return build(expected, null, DocumentVerificationStatus.MISSING);
        }
        String seen = documentDates.stream().sorted().map(LocalDate::toString).limit(6)
                .reduce((a, b) -> a + ", " + b).orElse(null);
        return build(expected, seen, DocumentVerificationStatus.MISMATCH);
    }

    private DocumentFieldCheck build(ExpectedField expected, String extracted,
                                     DocumentVerificationStatus status) {
        return DocumentFieldCheck.builder()
                .field(expected.key())
                .label(expected.label())
                .expected(expected.value())
                .extracted(isBlank(extracted) ? null : extracted)
                .status(status)
                .build();
    }

    /** Verdict global = le plus sévère des verdicts unitaires. */
    private DocumentVerificationStatus overall(List<DocumentFieldCheck> checks) {
        if (checks.isEmpty()) {
            return DocumentVerificationStatus.UNSUPPORTED;
        }
        if (checks.stream().anyMatch(c -> c.getStatus() == DocumentVerificationStatus.MISMATCH)) {
            return DocumentVerificationStatus.MISMATCH;
        }
        if (checks.stream().anyMatch(c -> c.getStatus() == DocumentVerificationStatus.MISSING)) {
            return DocumentVerificationStatus.MISSING;
        }
        return DocumentVerificationStatus.MATCH;
    }

    private String summarize(DocumentVerificationStatus status, List<DocumentFieldCheck> checks) {
        long mismatches = checks.stream()
                .filter(c -> c.getStatus() == DocumentVerificationStatus.MISMATCH).count();
        long missing = checks.stream()
                .filter(c -> c.getStatus() == DocumentVerificationStatus.MISSING).count();
        return switch (status) {
            case MATCH -> "Les " + checks.size()
                    + " information(s) lues sur le document concordent avec les données attendues.";
            case MISMATCH -> mismatches + " information(s) du document contredisent les données attendues"
                    + (missing > 0 ? " et " + missing + " sont introuvables." : ".");
            case MISSING -> missing + " information(s) attendues n'ont pas été retrouvées sur le document.";
            case UNSUPPORTED -> "Aucune information à confronter automatiquement pour ce document.";
            case ERROR -> "L'analyse automatique du document a échoué.";
        };
    }

    /** Confiance globale Azure, à défaut moyenne des confiances par champ. */
    private BigDecimal confidenceOf(AnalyzedDocument analyzed) {
        Double confidence = analyzed.confidence();
        if (confidence == null && !analyzed.confidences().isEmpty()) {
            confidence = analyzed.confidences().values().stream()
                    .mapToDouble(Double::doubleValue).average().orElse(0d);
        }
        return confidence == null ? null : BigDecimal.valueOf(confidence).setScale(4, RoundingMode.HALF_UP);
    }

    // ----- normalisation texte -----

    private boolean matches(String expected, String extracted) {
        String a = normalize(expected);
        String b = normalize(extracted);
        return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || a.contains(b) || b.contains(a));
    }

    private boolean contains(String content, String expected) {
        String haystack = normalize(content);
        String needle = normalize(expected);
        return !needle.isEmpty() && haystack.contains(needle);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String stripped = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return stripped.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ----- extraction de dates -----

    private static final Pattern NUMERIC_DATE =
            Pattern.compile("\\b(\\d{1,4})[/\\-.](\\d{1,2})[/\\-.](\\d{2,4})\\b");
    private static final Pattern TEXTUAL_DATE = Pattern.compile(
            "\\b(\\d{1,2})\\s+(janvier|fevrier|mars|avril|mai|juin|juillet|aout|septembre|octobre|novembre|decembre)"
                    + "\\s+(\\d{4})\\b");
    private static final List<String> MONTHS = List.of(
            "janvier", "fevrier", "mars", "avril", "mai", "juin",
            "juillet", "aout", "septembre", "octobre", "novembre", "decembre");

    /**
     * Recense toutes les dates lisibles du document, quel que soit leur format. Une date
     * ambiguë (12/01/2026) est retenue dans ses deux lectures jour/mois : mieux vaut accepter
     * une date correcte que crier à l'écart sur une convention d'écriture.
     */
    private Set<LocalDate> extractDates(String content) {
        Set<LocalDate> dates = new HashSet<>();
        if (content == null || content.isBlank()) {
            return dates;
        }

        Matcher numeric = NUMERIC_DATE.matcher(content);
        while (numeric.find()) {
            int a = Integer.parseInt(numeric.group(1));
            int b = Integer.parseInt(numeric.group(2));
            int c = Integer.parseInt(numeric.group(3));
            if (numeric.group(1).length() == 4) {
                addDate(dates, a, b, c);                 // aaaa-mm-jj
            } else {
                int year = c < 100 ? 2000 + c : c;
                addDate(dates, year, b, a);              // jj/mm/aaaa
                addDate(dates, year, a, b);              // mm/jj/aaaa (lecture alternative)
            }
        }

        String plain = Normalizer.normalize(content, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        Matcher textual = TEXTUAL_DATE.matcher(plain);
        while (textual.find()) {
            addDate(dates,
                    Integer.parseInt(textual.group(3)),
                    MONTHS.indexOf(textual.group(2)) + 1,
                    Integer.parseInt(textual.group(1)));
        }
        return dates;
    }

    private void addDate(Set<LocalDate> dates, int year, int month, int day) {
        try {
            dates.add(LocalDate.of(year, month, day));
        } catch (DateTimeException ignored) {
            // Combinaison impossible (31/02, mois 13…) : ce n'était pas une date.
        }
    }
}
