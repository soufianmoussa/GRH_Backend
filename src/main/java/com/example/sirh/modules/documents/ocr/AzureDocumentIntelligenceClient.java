package com.example.sirh.modules.documents.ocr;

import com.example.sirh.shared.exception.ServiceUnavailableException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client minimal de l'API REST Azure AI Document Intelligence.
 *
 * <p>Même parti pris que {@code GeminiClient} : {@link RestClient} natif Spring, aucune dépendance
 * SDK ajoutée au projet. La clé transite dans l'en-tête {@code Ocp-Apim-Subscription-Key} (jamais
 * dans l'URL, pour ne pas fuiter dans les logs d'accès).</p>
 *
 * <p>L'analyse est une opération longue en deux temps, conformément au contrat Azure :
 * un {@code POST …:analyze} renvoie {@code 202 Accepted} + en-tête {@code Operation-Location},
 * que l'on interroge jusqu'à {@code succeeded} / {@code failed} (ou expiration du budget de temps).</p>
 */
@Slf4j
@Component
@EnableConfigurationProperties(AzureDocumentIntelligenceProperties.class)
public class AzureDocumentIntelligenceClient {

    private final AzureDocumentIntelligenceProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AzureDocumentIntelligenceClient(AzureDocumentIntelligenceProperties properties,
                                           RestClient.Builder builder,
                                           ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));

        this.restClient = builder.requestFactory(requestFactory).build();
    }

    /** Vrai si un endpoint et une clé ont été provisionnés : sinon l'OCR est simplement indisponible. */
    public boolean isConfigured() {
        return properties.isConfigured();
    }

    public AzureDocumentIntelligenceProperties properties() {
        return properties;
    }

    /**
     * Analyse le contenu binaire d'un document et renvoie les champs extraits.
     *
     * @param content     octets du fichier (PDF ou image)
     * @param contentType type MIME du fichier ; {@code application/octet-stream} par défaut
     * @param modelId     modèle Azure à appliquer (ex. {@code prebuilt-idDocument}, {@code prebuilt-read})
     * @throws ServiceUnavailableException si l'OCR n'est pas configuré, injoignable, ou en échec
     */
    public AnalyzedDocument analyze(byte[] content, String contentType, String modelId) {
        if (!isConfigured()) {
            throw new ServiceUnavailableException(
                    "La vérification OCR n'est pas configurée (endpoint ou clé Azure manquants). "
                            + "Contactez l'administrateur.");
        }
        if (content == null || content.length == 0) {
            throw new ServiceUnavailableException("Le document est vide : analyse OCR impossible.");
        }

        try {
            String operationLocation = submitAnalysis(content, contentType, modelId);
            JsonNode result = pollUntilDone(operationLocation, modelId);
            return parse(result, modelId);

        } catch (HttpStatusCodeException ex) {
            // Ne jamais journaliser le corps complet (il contient le texte du document).
            log.warn("Azure Document Intelligence a rejeté la requête status={} body={}",
                    ex.getStatusCode().value(), truncate(ex.getResponseBodyAsString()));
            if (ex.getStatusCode().value() == 429) {
                throw new ServiceUnavailableException(
                        "Service OCR temporairement surchargé (quota atteint). Réessayez dans un instant.");
            }
            if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403) {
                throw new ServiceUnavailableException(
                        "Clé ou endpoint Azure invalides : la vérification OCR est refusée par le service.");
            }
            throw new ServiceUnavailableException(
                    "Le service OCR a refusé le document (format ou taille non supportés).");
        } catch (ResourceAccessException ex) {
            log.warn("Azure Document Intelligence injoignable : {}", ex.getMessage());
            throw new ServiceUnavailableException(
                    "Impossible de contacter le service OCR. Vérifiez la connexion et réessayez.");
        } catch (ServiceUnavailableException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Analyse OCR interrompue. Réessayez.");
        } catch (RuntimeException ex) {
            log.error("Erreur inattendue pendant l'analyse OCR (model={})", modelId, ex);
            throw new ServiceUnavailableException("Une erreur est survenue pendant l'analyse OCR.");
        }
    }

    /** Poste le binaire et renvoie l'URL de suivi de l'opération longue. */
    private String submitAnalysis(byte[] content, String contentType, String modelId) {
        String uri = properties.endpoint()
                + "/documentintelligence/documentModels/" + modelId
                + ":analyze?api-version=" + properties.apiVersion();

        ResponseEntity<Void> response = restClient.post()
                .uri(uri)
                .header("Ocp-Apim-Subscription-Key", properties.apiKey())
                .contentType(mediaType(contentType))
                .body(content)
                .retrieve()
                .toBodilessEntity();

        String operationLocation = response.getHeaders().getFirst("Operation-Location");
        if (operationLocation == null || operationLocation.isBlank()) {
            operationLocation = response.getHeaders().getFirst(HttpHeaders.LOCATION);
        }
        if (operationLocation == null || operationLocation.isBlank()) {
            throw new ServiceUnavailableException(
                    "Réponse OCR inattendue : aucune opération d'analyse à suivre.");
        }
        return operationLocation;
    }

    /** Interroge l'opération jusqu'à son issue, dans la limite du budget de temps configuré. */
    private JsonNode pollUntilDone(String operationLocation, String modelId) throws InterruptedException {
        long deadline = System.currentTimeMillis() + properties.timeoutSeconds() * 1000L;

        while (System.currentTimeMillis() < deadline) {
            Thread.sleep(properties.pollIntervalMs());

            // Le corps est lu en texte puis parsé avec l'ObjectMapper du projet : la conversion HTTP
            // de Spring Boot 4 s'appuie sur Jackson 3, incompatible avec les JsonNode Jackson 2.
            String raw = restClient.get()
                    .uri(operationLocation)
                    .header("Ocp-Apim-Subscription-Key", properties.apiKey())
                    .retrieve()
                    .body(String.class);

            JsonNode body = readTree(raw);
            String status = body == null ? null : body.path("status").asText("");
            if ("succeeded".equalsIgnoreCase(status)) {
                return body.path("analyzeResult");
            }
            if ("failed".equalsIgnoreCase(status)) {
                log.warn("Analyse OCR en échec (model={}) : {}", modelId,
                        truncate(body.path("error").toString()));
                throw new ServiceUnavailableException(
                        "Le service OCR n'a pas pu analyser ce document. Vérifiez sa lisibilité.");
            }
        }
        throw new ServiceUnavailableException(
                "L'analyse OCR a dépassé le délai imparti. Réessayez ou validez manuellement.");
    }

    /**
     * Aplatit la réponse Azure : texte intégral + champs du premier document reconnu, chaque champ
     * étant réduit à sa meilleure représentation textuelle ({@code valueString}, {@code valueDate}, …).
     */
    private AnalyzedDocument parse(JsonNode analyzeResult, String modelId) {
        Map<String, String> fields = new LinkedHashMap<>();
        Map<String, Double> confidences = new LinkedHashMap<>();
        Double documentConfidence = null;

        String content = analyzeResult == null ? "" : analyzeResult.path("content").asText("");

        JsonNode documents = analyzeResult == null ? null : analyzeResult.path("documents");
        if (documents != null && documents.isArray() && !documents.isEmpty()) {
            JsonNode document = documents.get(0);
            if (document.hasNonNull("confidence")) {
                documentConfidence = document.get("confidence").asDouble();
            }
            JsonNode fieldsNode = document.path("fields");
            fieldsNode.properties().forEach(entry -> {
                String value = fieldValue(entry.getValue());
                if (value != null && !value.isBlank()) {
                    fields.put(entry.getKey(), value.trim());
                    if (entry.getValue().hasNonNull("confidence")) {
                        confidences.put(entry.getKey(), entry.getValue().get("confidence").asDouble());
                    }
                }
            });
        }
        return new AnalyzedDocument(modelId, content, fields, confidences, documentConfidence);
    }

    /** Extrait la valeur d'un champ Azure, quel que soit son type déclaré. */
    private String fieldValue(JsonNode field) {
        for (String key : new String[]{"valueString", "valueDate", "valueNumber", "valuePhoneNumber",
                "valueCountryRegion", "valueSelectionMark", "valueTime", "valueInteger"}) {
            if (field.hasNonNull(key)) {
                return field.get(key).asText();
            }
        }
        return field.hasNonNull("content") ? field.get("content").asText() : null;
    }

    private JsonNode readTree(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(raw);
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new ServiceUnavailableException("Réponse OCR illisible : analyse abandonnée.");
        }
    }

    private MediaType mediaType(String contentType) {
        try {
            return contentType == null || contentType.isBlank()
                    ? MediaType.APPLICATION_OCTET_STREAM
                    : MediaType.parseMediaType(contentType);
        } catch (RuntimeException ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private String truncate(String body) {
        if (body == null || body.isBlank()) {
            return "(empty)";
        }
        return body.length() > 300 ? body.substring(0, 300) + "..." : body;
    }
}
